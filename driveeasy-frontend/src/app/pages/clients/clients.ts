import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Api, Client } from '../../core/api';

@Component({
  imports: [CommonModule, FormsModule, RouterLink],
  selector: 'app-clients',
  styleUrl: './clients.css',
  templateUrl: './clients.html',
})
export class Clients implements OnInit {
  private readonly api = inject(Api);
  private readonly changeDetector = inject(ChangeDetectorRef);
  clients: Client[] = [];
  search = '';
  page = 0;
  readonly pageSize = 10;
  showForm = false;
  error = '';
  model: Partial<Client> = {
    cin: '', nom: '', prenom: '', dateNaissance: '',
    email: '', telephone: '', adresse: '', numeroPermis: '', dateExpirationPermis: ''
  };

  ngOnInit() { this.load(); }
  load() {
    this.error = '';
    this.page = 0;
    this.api.getClients(this.search).subscribe({
      next: value => { this.clients = value; this.changeDetector.markForCheck(); },
      error: () => {
        this.clients = [];
        this.error = 'Impossible de charger les clients. Vérifiez que le backend est démarré.';
        this.changeDetector.markForCheck();
      }
    });
  }

  visibleClients() {
    const start = this.page * this.pageSize;
    return this.clients.slice(start, start + this.pageSize);
  }

  pageCount() { return Math.ceil(this.clients.length / this.pageSize); }
  previousPage() { this.page = Math.max(0, this.page - 1); }
  nextPage() { if (this.page + 1 < this.pageCount()) this.page++; }

  isPermitExpired(client: Client) {
    const expiry = new Date(`${client.dateExpirationPermis}T00:00:00`);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    return expiry < today;
  }

  expiredPermitCount() { return this.clients.filter(client => this.isPermitExpired(client)).length; }

  create() {
    this.error = '';
    this.api.createClient(this.model).subscribe({
      next: () => { this.showForm = false; this.model = { cin: '', nom: '', prenom: '', dateNaissance: '', email: '', telephone: '', adresse: '', numeroPermis: '', dateExpirationPermis: '' }; this.changeDetector.markForCheck(); this.load(); },
      error: err => { this.error = err.error?.message || 'Impossible d’enregistrer le client'; this.changeDetector.markForCheck(); }
    });
  }
}
