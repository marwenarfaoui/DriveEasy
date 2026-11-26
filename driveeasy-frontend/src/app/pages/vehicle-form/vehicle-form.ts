import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Api, Vehicle } from '../../core/api';

@Component({
  imports: [CommonModule, ReactiveFormsModule],
  selector: 'app-vehicle-form',
  styleUrl: './vehicle-form.css',
  templateUrl: './vehicle-form.html',
})
export class VehicleForm implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly api = inject(Api);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  id: number | null = null;
  error = '';
  readonly currentYear = new Date().getFullYear();
  readonly form = this.formBuilder.nonNullable.group({
    immatriculation: ['', [Validators.required, Validators.maxLength(20)]],
    marque: ['', [Validators.required, Validators.maxLength(50)]],
    modele: ['', [Validators.required, Validators.maxLength(50)]],
    annee: [this.currentYear, [Validators.required, Validators.min(1990), Validators.max(this.currentYear)]],
    couleur: [''],
    carburant: ['ESSENCE', Validators.required],
    boite: ['MANUELLE', Validators.required],
    categorie: ['ECONOMIQUE', Validators.required],
    nbPlaces: [5, [Validators.required, Validators.min(1), Validators.max(9)]],
    kilometrage: [0, [Validators.required, Validators.min(0)]],
    prixJournalier: [100, [Validators.required, Validators.min(0.01)]],
    statut: ['DISPONIBLE', Validators.required],
    imageUrl: [''],
  });

  ngOnInit() {
    const param = this.route.snapshot.paramMap.get('id');
    if (param) {
      this.id = Number(param);
      this.api.getVehicle(this.id).subscribe({
        next: value => { this.form.patchValue(value); this.changeDetector.markForCheck(); },
        error: err => { this.error = err.error?.message || 'Impossible de charger le véhicule'; this.changeDetector.markForCheck(); }
      });
    }
  }

  save() {
    this.error = '';
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const requestBody: Partial<Vehicle> = this.form.getRawValue();
    const request = this.id
      ? this.api.updateVehicle(this.id, requestBody)
      : this.api.createVehicle(requestBody);
    request.subscribe({
      next: () => this.router.navigate(['/vehicules']),
      error: err => { this.error = err.error?.message || 'Impossible d’enregistrer le véhicule'; this.changeDetector.markForCheck(); }
    });
  }
}
