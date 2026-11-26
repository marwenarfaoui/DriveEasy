import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Api, Location } from '../../core/api';

@Component({
  imports: [CommonModule, FormsModule, RouterLink],
  selector: 'app-locations',
  styleUrl: './locations.css',
  templateUrl: './locations.html',
})
export class Locations implements OnInit {
  private readonly api = inject(Api);
  private readonly changeDetector = inject(ChangeDetectorRef);
  locations: Location[] = [];
  statut = '';
  dateDebut = '';
  dateFin = '';
  page = 0;
  readonly pageSize = 10;
  totalPages = 0;
  totalElements = 0;
  error = '';

  ngOnInit() { this.load(); }
  load(resetPage = false) {
    if (resetPage) this.page = 0;
    this.error = '';
    const params: Record<string, string> = { size: String(this.pageSize), page: String(this.page) };
    if (this.statut) params['statut'] = this.statut;
    if (this.dateDebut) params['dateDebut'] = this.dateDebut;
    if (this.dateFin) params['dateFin'] = this.dateFin;
    this.api.getLocations(params).subscribe({
      next: value => {
        this.locations = value.content;
        this.totalPages = value.totalPages;
        this.totalElements = value.totalElements;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.locations = [];
        this.error = 'Impossible de charger les locations. Vérifiez que le backend est démarré.';
        this.changeDetector.markForCheck();
      }
    });
  }
  previousPage() {
    if (this.page > 0) {
      this.page--;
      this.load();
    }
  }
  nextPage() {
    if (this.page + 1 < this.totalPages) {
      this.page++;
      this.load();
    }
  }
  start(location: Location) {
    this.api.startLocation(location.id).subscribe({
      next: () => this.load(),
      error: err => { this.error = err.error?.message || 'Départ impossible'; this.changeDetector.markForCheck(); }
    });
  }
  cancel(location: Location) {
    this.api.cancelLocation(location.id).subscribe({
      next: () => this.load(),
      error: err => { this.error = err.error?.message || 'Annulation impossible'; this.changeDetector.markForCheck(); }
    });
  }
}
