import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Api, Location, LocationDetail } from '../../core/api';

@Component({
  imports: [CommonModule, FormsModule],
  selector: 'app-location-return',
  styleUrl: './location-return.css',
  templateUrl: './location-return.html',
})
export class LocationReturn implements OnInit {
  private readonly api = inject(Api);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  detail: LocationDetail | null = null;
  completedLocation: Location | null = null;
  kmRetour: number | null = null;
  dateRetour = '';
  error = '';

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.api.getLocation(id).subscribe({
      next: value => { this.detail = value; this.changeDetector.markForCheck(); },
      error: err => { this.error = err.error?.message || 'Impossible de charger la location'; this.changeDetector.markForCheck(); }
    });
  }

  submit() {
    this.error = '';
    if (this.kmRetour === null) return;
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.api.returnLocation(id, { kmRetour: this.kmRetour, dateRetour: this.dateRetour || undefined }).subscribe({
      next: value => { this.completedLocation = value; this.changeDetector.markForCheck(); },
      error: err => { this.error = err.error?.message || 'Impossible d’enregistrer le retour'; this.changeDetector.markForCheck(); }
    });
  }

  printReceipt() {
    document.body.classList.add('printing-return-receipt');
    window.addEventListener('afterprint', () => document.body.classList.remove('printing-return-receipt'), { once: true });
    window.print();
  }

  backToLocations() { this.router.navigate(['/locations']); }
}
