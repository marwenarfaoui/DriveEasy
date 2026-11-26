import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Api, AvailableVehicle, Client, PriceSimulation } from '../../core/api';

@Component({
  imports: [CommonModule, FormsModule],
  selector: 'app-location-new',
  styleUrl: './location-new.css',
  templateUrl: './location-new.html',
})
export class LocationNew implements OnInit {
  private readonly api = inject(Api);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private readonly router = inject(Router);
  clients: Client[] = [];
  vehicles: AvailableVehicle[] = [];
  clientId: number | null = null;
  vehicleId: number | null = null;
  step = 1;
  dateDebut = '';
  dateFinPrevue = '';
  simulation: PriceSimulation | null = null;
  loadingVehicles = false;
  checkingEligibility = false;
  error = '';

  ngOnInit() {
    this.api.getClients().subscribe({
      next: value => { this.clients = value; this.changeDetector.markForCheck(); },
      error: () => { this.error = 'Impossible de charger les clients. Vérifiez que le backend est démarré.'; this.changeDetector.markForCheck(); }
    });
  }

  loadAvailable() {
    this.simulation = null;
    if (!this.dateDebut || !this.dateFinPrevue) return;
    this.error = '';
    this.vehicleId = null;
    this.loadingVehicles = true;
    this.api.getAvailableVehicles(this.dateDebut, this.dateFinPrevue).subscribe({
      next: value => {
        this.vehicles = value;
        this.loadingVehicles = false;
        this.step = 2;
        this.changeDetector.markForCheck();
      },
      error: err => {
        this.loadingVehicles = false;
        this.error = err.error?.message || 'Impossible de charger les véhicules disponibles';
        this.changeDetector.markForCheck();
      }
    });
  }

  continueToVehicles() {
    this.error = '';
    if (!this.clientId || !this.dateDebut || !this.dateFinPrevue) {
      this.error = 'Sélectionnez un client et les deux dates pour continuer.';
      return;
    }
    if (new Date(`${this.dateFinPrevue}T00:00:00`) <= new Date(`${this.dateDebut}T00:00:00`)) {
      this.error = 'La date de fin doit être postérieure à la date de début.';
      return;
    }
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    if (new Date(`${this.dateDebut}T00:00:00`) < today) {
      this.error = 'La date de début ne peut pas être dans le passé.';
      return;
    }
    this.error = '';
    this.checkingEligibility = true;
    this.api.getEligibility(this.clientId, this.dateFinPrevue).subscribe({
      next: eligibility => {
        this.checkingEligibility = false;
        if (!eligibility.eligible) {
          this.error = `Client non éligible : ${eligibility.raison}`;
          this.changeDetector.markForCheck();
          return;
        }
        this.loadAvailable();
      },
      error: err => {
        this.checkingEligibility = false;
        this.error = err.error?.message || 'Impossible de vérifier l’éligibilité du client.';
        this.changeDetector.markForCheck();
      }
    });
  }

  back() {
    this.error = '';
    this.step = Math.max(1, this.step - 1);
  }

  selectedClientName() {
    const client = this.clients.find(value => value.id === this.clientId);
    return client ? `${client.nom} ${client.prenom}` : '—';
  }

  selectedVehicleName() {
    const vehicle = this.vehicles.find(value => value.id === this.vehicleId);
    return vehicle ? `${vehicle.marque} ${vehicle.modele}` : '—';
  }

  simulate() {
    this.error = '';
    if (!this.clientId || !this.vehicleId || !this.dateDebut || !this.dateFinPrevue) {
      this.error = 'Choisissez un véhicule avant de calculer le tarif.';
      return;
    }
    this.api.simulate({
      clientId: this.clientId,
      vehiculeId: this.vehicleId,
      dateDebut: this.dateDebut,
      dateFinPrevue: this.dateFinPrevue
    }).subscribe({
      next: value => { this.simulation = value; this.step = 3; this.changeDetector.markForCheck(); },
      error: err => { this.error = err.error?.message || 'Simulation impossible'; this.changeDetector.markForCheck(); }
    });
  }

  create() {
    this.error = '';
    if (!this.clientId || !this.vehicleId || !this.simulation) {
      this.error = 'Calculez le prix avant de confirmer la réservation.';
      return;
    }
    this.api.createLocation({
      clientId: this.clientId,
      vehiculeId: this.vehicleId,
      dateDebut: this.dateDebut,
      dateFinPrevue: this.dateFinPrevue
    }).subscribe({
      next: () => this.router.navigate(['/locations']),
      error: err => { this.error = err.error?.message || 'Création impossible'; this.changeDetector.markForCheck(); }
    });
  }
}
