import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Router } from '@angular/router';
import { SidebarComponent } from '../shared/sidebar/sidebar.component';

@Component({
  selector: 'app-livreur-layout',
  standalone: true,
  imports: [CommonModule, RouterModule, SidebarComponent],
  templateUrl: './livreur-layout.component.html',
  styleUrls: ['./livreur-layout.component.css']
})
export class LivreurLayoutComponent {
  livreurName = 'Livreur';

  constructor(private router: Router) { }

  logout(): void {
    this.router.navigate(['/test']);
  }
}
