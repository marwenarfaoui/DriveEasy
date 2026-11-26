import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Api, Vehicle } from '../../core/api';

@Component({
  imports: [CommonModule, FormsModule, RouterLink],
  selector: 'app-vehicles',
  styleUrl: './vehicles.css',
  templateUrl: './vehicles.html',
})
export class Vehicles implements OnInit {
  private readonly api = inject(Api);
  private readonly changeDetector = inject(ChangeDetectorRef);
  vehicles: Vehicle[] = [];
  search = '';
  carburant = '';
  statut = '';
  prixMax = '';
  sort = 'price-asc';
  page = 0;
  readonly pageSize = 6;
  error = '';
  favorites = new Set<number>();

  ngOnInit() { this.load(); }

  load() {
    this.error = '';
    this.page = 0;
    const params: Record<string, string> = {};
    if (this.carburant) params['carburant'] = this.carburant;
    if (this.statut) params['statut'] = this.statut;
    if (this.prixMax) params['prixMax'] = this.prixMax;
    this.api.getVehicles(params).subscribe({
      next: value => { this.vehicles = value; this.changeDetector.markForCheck(); },
      error: () => {
        this.vehicles = [];
        this.error = 'Le catalogue ne peut pas être chargé. Vérifiez que les services DriveEasy sont démarrés.';
        this.changeDetector.markForCheck();
      }
    });
  }

  photo(vehicle: Vehicle) { return this.api.vehiclePhoto(vehicle); }
  isFavorite(vehicle: Vehicle) { return this.favorites.has(vehicle.id); }
  toggleFavorite(vehicle: Vehicle, event: Event) {
    event.stopPropagation();
    this.favorites.has(vehicle.id) ? this.favorites.delete(vehicle.id) : this.favorites.add(vehicle.id);
  }

  photoFailed(event: Event) {
    const image = event.target as HTMLImageElement;
    image.onerror = null;
    image.src = '/cars/photo-1492144534655-ae79c964c9d7.jpg';
  }

  visible() {
    const matching = this.matchingVehicles();
    const sorted = [...matching].sort((a, b) => {
      switch (this.sort) {
        case 'price-desc': return b.prixJournalier - a.prixJournalier;
        case 'year-desc': return b.annee - a.annee;
        case 'name-asc': return `${a.marque} ${a.modele}`.localeCompare(`${b.marque} ${b.modele}`);
        default: return a.prixJournalier - b.prixJournalier;
      }
    });
    const start = this.page * this.pageSize;
    return sorted.slice(start, start + this.pageSize);
  }

  matchingCount() {
    return this.matchingVehicles().length;
  }

  private matchingVehicles() {
    const q = this.search.trim().toLowerCase();
    return q ? this.vehicles.filter(v => `${v.marque} ${v.modele} ${v.immatriculation}`.toLowerCase().includes(q)) : this.vehicles;
  }

  changeSearch() { this.page = 0; }
  changeSort() { this.page = 0; }
  previousPage() { this.page = Math.max(0, this.page - 1); }
  nextPage() { if (this.page + 1 < this.pageCount()) this.page++; }
  pageCount() { return Math.ceil(this.matchingCount() / this.pageSize); }

  remove(vehicle: Vehicle) {
    if (confirm(`Supprimer ${vehicle.marque} ${vehicle.modele} ?`)) {
      this.api.deleteVehicle(vehicle.id).subscribe({
        next: () => this.load(),
        error: err => { this.error = err.error?.message || 'Impossible de supprimer ce véhicule'; this.changeDetector.markForCheck(); }
      });
    }
  }
}
