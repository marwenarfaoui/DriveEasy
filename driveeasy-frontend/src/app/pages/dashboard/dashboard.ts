import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Api, Stats, Vehicle } from '../../core/api';
import { RouterLink } from '@angular/router';

@Component({
  imports: [CommonModule, RouterLink],
  selector: 'app-dashboard',
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  private readonly api = inject(Api);
  private readonly changeDetector = inject(ChangeDetectorRef);
  stats: Stats | null = null;
  vehicles: Vehicle[] = [];
  backendUnavailable = false;

  ngOnInit() {
    this.api.getStats().subscribe({
      next: value => { this.stats = value; this.changeDetector.markForCheck(); },
      error: () => { this.backendUnavailable = true; this.changeDetector.markForCheck(); }
    });
    this.api.getVehicles().subscribe({
      next: value => { this.vehicles = value; this.changeDetector.markForCheck(); },
      error: () => { this.backendUnavailable = true; this.changeDetector.markForCheck(); }
    });
  }

  count(status: string) {
    return this.vehicles.filter(v => v.statut === status).length;
  }

  percent(value: number) {
    return this.vehicles.length ? value * 100 / this.vehicles.length : 0;
  }

  topVehiclePercent(value: number) {
    const maximum = Math.max(...(this.stats?.topVehicules.map(vehicle => vehicle.nbLocations) ?? [0]));
    return maximum ? value * 100 / maximum : 0;
  }

  photo(vehicle: Vehicle) { return this.api.vehiclePhoto(vehicle); }
}
