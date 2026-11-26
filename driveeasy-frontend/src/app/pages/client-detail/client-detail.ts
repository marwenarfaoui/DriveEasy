import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Api, Client, Eligibility, Location } from '../../core/api';

@Component({
  imports: [CommonModule, RouterLink],
  selector: 'app-client-detail',
  styleUrl: './client-detail.css',
  templateUrl: './client-detail.html',
})
export class ClientDetail implements OnInit {
  private readonly api = inject(Api);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private readonly route = inject(ActivatedRoute);
  client: Client | null = null;
  eligibility: Eligibility | null = null;
  locations: Location[] = [];
  error = '';
  historyError = '';

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.api.getClient(id).subscribe({
      next: value => { this.client = value; this.changeDetector.markForCheck(); },
      error: err => { this.error = err.error?.message || 'Impossible de charger le profil client'; this.changeDetector.markForCheck(); }
    });
    this.api.getEligibility(id).subscribe({
      next: value => { this.eligibility = value; this.changeDetector.markForCheck(); },
      error: err => { this.error = err.error?.message || 'Impossible de vérifier l’éligibilité'; this.changeDetector.markForCheck(); }
    });
    this.api.getClientLocations(id).subscribe({
      next: value => { this.locations = value.content; this.changeDetector.markForCheck(); },
      error: () => { this.historyError = 'Impossible de charger l’historique des locations'; this.changeDetector.markForCheck(); }
    });
  }
}
