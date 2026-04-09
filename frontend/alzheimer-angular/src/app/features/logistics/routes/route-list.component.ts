import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouteService, RouteResponse, RouteRequest, RouteStatus, RouteStopResponse, RouteStopRequest } from '../../../services/route.service';
import { StaffService } from '../../../services/staff.service';
import { MealSlotService } from '../../../services/meal-slot.service';
import { PatientService } from '../../../services/patient.service';
import { RouteStopService } from '../../../services/route-stop.service';
import { MessageService, ConfirmationService } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { DialogModule } from 'primeng/dialog';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { CalendarModule } from 'primeng/calendar';
import { DropdownModule } from 'primeng/dropdown';

@Component({
    selector: 'app-route-list',
    standalone: true,
    imports: [
        CommonModule, FormsModule,
        TableModule, ButtonModule, InputTextModule, CalendarModule, DropdownModule,
        DialogModule, ToastModule, ConfirmDialogModule
    ],
    providers: [MessageService, ConfirmationService],
    templateUrl: './route-list.component.html',
    styleUrl: './route-list.component.scss'
})
export class RouteListComponent implements OnInit {
    private service = inject(RouteService);
    private staffService = inject(StaffService);
    private slotService = inject(MealSlotService);
    private patientService = inject(PatientService);
    private stopService = inject(RouteStopService);
    private messageService = inject(MessageService);
    private confirmationService = inject(ConfirmationService);
    private router = inject(Router);

    routes = signal<RouteResponse[]>([]);
    loading = signal(false);

    staffOptions: { label: string, value: number }[] = [];
    slotOptions: { label: string, value: number }[] = [];
    patientOptions: { label: string, value: number }[] = [];

    dialogVisible = signal(false);
    dialogMode = signal<'create' | 'edit'>('create');
    editingId = signal<number | null>(null);
    dateObj: Date | null = null;
    formModel: any = { routeDate: '', mealSlotId: null, staffId: null, label: '' };

    addStopVisible = signal(false);
    stopForm: RouteStopRequest = { patientId: 0, stopOrder: 1, notes: '' };

    detailsVisible = signal(false);
    selectedRoute = signal<RouteResponse | null>(null);
    stops = signal<RouteStopResponse[]>([]);

    ngOnInit() {
        this.load();
        this.loadOptions();
    }

    load() {
        this.loading.set(true);
        this.service.getAll().subscribe({
            next: (data) => { this.routes.set(data); this.loading.set(false); },
            error: () => { this.loading.set(false); this.error('Could not load routes.'); }
        });
    }

    loadOptions() {
        this.staffService.getActive().subscribe(data => {
            this.staffOptions = data.map(s => ({ label: s.fullName || s.username, value: s.id }));
        });
        this.slotService.getAll().subscribe(data => {
            this.slotOptions = data.map(s => ({ label: `${s.mealType} - ${s.time}`, value: s.id }));
        });
        this.patientService.getAll().subscribe((data: any) => {
            this.patientOptions = (data as any[]).map(p => ({ label: `${p.patientCode} - ${p.firstName} ${p.lastName}`, value: p.id }));
        });
    }

    openCreate() {
        this.dialogMode.set('create');
        this.editingId.set(null);
        this.dateObj = new Date();
        this.formModel = { routeDate: '', mealSlotId: null, staffId: null, label: '' };
        this.dialogVisible.set(true);
    }

    openEdit(r: RouteResponse) {
        this.dialogMode.set('edit');
        this.editingId.set(r.id);
        this.dateObj = new Date(r.routeDate);
        this.formModel = {
            routeDate: r.routeDate,
            mealSlotId: r.mealSlotId,
            staffId: r.staffId,
            label: r.label || ''
        };
        this.dialogVisible.set(true);
    }

    save() {
        if (!this.dateObj || !this.formModel.mealSlotId || !this.formModel.staffId) {
            let missing = [];
            if (!this.dateObj) missing.push('Date');
            if (!this.formModel.staffId) missing.push('Staff');
            if (!this.formModel.mealSlotId) missing.push('Créneau');

            this.messageService.add({
                severity: 'warn',
                summary: 'Required Fields',
                detail: `Please fill: ${missing.join(', ')}`
            });

            if (this.slotOptions.length === 0) {
                this.messageService.add({
                    severity: 'info',
                    summary: 'Note',
                    detail: 'No meal slots configured. Go to "Meal Slots" to create one.',
                    sticky: true
                });
            }
            return;
        }
        this.formModel.routeDate = this.dateObj.toISOString().substring(0, 10);

        const obs = this.dialogMode() === 'create'
            ? this.service.create(this.formModel)
            : this.service.update(this.editingId()!, this.formModel);

        obs.subscribe({
            next: () => { this.dialogVisible.set(false); this.load(); this.success('Route saved.'); },
            error: (e) => this.error(e?.error?.error || 'Operation failed.')
        });
    }

    advanceStatus(r: RouteResponse) {
        let nextStatus: RouteStatus | null = null;
        if (r.status === RouteStatus.DRAFT) nextStatus = RouteStatus.PLANNED;
        else if (r.status === RouteStatus.PLANNED) nextStatus = RouteStatus.IN_PROGRESS;
        else if (r.status === RouteStatus.IN_PROGRESS) nextStatus = RouteStatus.DONE;

        if (nextStatus) {
            // Guard: Cannot start a route without stops
            if (nextStatus === RouteStatus.IN_PROGRESS) {
                this.stopService.getStops(r.id).subscribe({
                    next: (stops) => {
                        if (!stops || stops.length === 0) {
                            this.messageService.add({
                                severity: 'error',
                                summary: 'Action blocked',
                                detail: 'Cannot start route: No stops (patients) assigned.'
                            });
                        } else {
                            this.executeStatusChange(r.id, nextStatus);
                        }
                    },
                    error: () => this.error('Could not verify stops.')
                });
            } else {
                this.executeStatusChange(r.id, nextStatus);
            }
        }
    }

    private executeStatusChange(routeId: number, status: RouteStatus) {
        this.service.changeStatus(routeId, status).subscribe({
            next: () => { this.load(); this.info(`Status changed to ${status}`); },
            error: () => this.error('Status change failed.')
        });
    }

    viewDetails(r: RouteResponse) {
        this.selectedRoute.set(r);
        this.loadStops(r.id);
        this.detailsVisible.set(true);
    }

    loadStops(routeId: number) {
        this.stopService.getStops(routeId).subscribe({
            next: (data) => this.stops.set(data),
            error: () => this.error('Could not load stops.')
        });
    }

    openAddStop() {
        const nextOrder = (this.stops().length || 0) + 1;
        this.stopForm = { patientId: 0, stopOrder: nextOrder, notes: '' };
        this.addStopVisible.set(true);
    }

    confirmAddStop() {
        if (!this.stopForm.patientId) return;
        const routeId = this.selectedRoute()?.id;
        if (!routeId) return;

        this.stopService.addStop(routeId, this.stopForm).subscribe({
            next: () => {
                this.addStopVisible.set(false);
                this.loadStops(routeId);
                this.success('Stop added.');
            },
            error: () => this.error('Error while adding stop.')
        });
    }

    removeStop(s: RouteStopResponse) {
        this.confirmationService.confirm({
            message: `Remove this stop?`,
            accept: () => {
                this.stopService.delete(s.id).subscribe({
                    next: () => {
                        this.loadStops(this.selectedRoute()!.id);
                        this.success('Stop removed.');
                    },
                    error: () => this.error('Error while removing stop.')
                });
            }
        });
    }

    delete(r: RouteResponse) {
        this.confirmationService.confirm({
            message: `Delete this route?`,
            accept: () => this.service.delete(r.id).subscribe({
                next: () => { this.load(); this.success('Route deleted.'); },
                error: () => this.error('Delete failed.')
            })
        });
    }

    navigateToMap(r: RouteResponse) {
        if (r.status !== RouteStatus.IN_PROGRESS) {
            this.messageService.add({
                severity: 'warn',
                summary: 'Action non autorisée',
                detail: 'Vous ne pouvez suivre que les tournées en cours (IN_PROGRESS).'
            });
            return;
        }
        this.router.navigate(['/map', r.id]);
    }

    private success(msg: string) { this.messageService.add({ severity: 'success', summary: 'Success', detail: msg }); }
    private info(msg: string) { this.messageService.add({ severity: 'info', summary: 'Info', detail: msg }); }
    private error(msg: string) { this.messageService.add({ severity: 'error', summary: 'Error', detail: msg }); }
}
