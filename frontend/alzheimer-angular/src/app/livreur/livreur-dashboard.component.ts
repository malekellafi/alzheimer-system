import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { SidebarComponent } from '../shared/sidebar/sidebar.component';

@Component({
  selector: 'app-livreur-dashboard',
  standalone: true,
  imports: [CommonModule, SidebarComponent],
  templateUrl: './livreur-dashboard.component.html',
  styleUrls: ['./livreur-dashboard.component.css']
})
export class LivreurDashboardComponent {
  currentDate = new Date();

  constructor(private router: Router) { }

  logout(): void {
    this.router.navigate(['/test']);
  }
}
