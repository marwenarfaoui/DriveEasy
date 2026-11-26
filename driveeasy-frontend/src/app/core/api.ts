import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface Vehicle {
  id: number;
  immatriculation: string;
  marque: string;
  modele: string;
  annee: number;
  couleur?: string;
  carburant: string;
  boite: string;
  categorie: string;
  nbPlaces: number;
  kilometrage: number;
  prixJournalier: number;
  statut: string;
  imageUrl?: string;
}

export interface Client {
  id: number;
  cin: string;
  nom: string;
  prenom: string;
  dateNaissance: string;
  email: string;
  telephone?: string;
  adresse?: string;
  numeroPermis: string;
  dateExpirationPermis: string;
  categorieClient: string;
  dateInscription: string;
}

export interface Location {
  id: number;
  clientId: number;
  vehiculeId: number;
  dateDebut: string;
  dateFinPrevue: string;
  dateRetourEffectif?: string;
  kmDepart?: number;
  kmRetour?: number;
  prixJournalierApplique: number;
  remiseFidelite: number;
  montantTotal: number;
  penalite: number;
  statut: string;
  dateCreation: string;
}

export interface Stats {
  chiffreAffaires: number;
  chiffreAffairesMois: number;
  tauxOccupation: number;
  locationsParStatut: Record<string, number>;
  topVehicules: { vehiculeId: number; libelle: string; nbLocations: number }[];
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface LocationDetail {
  location: Location;
  client: Pick<Client, 'id' | 'nom' | 'prenom' | 'email' | 'categorieClient'>;
  vehicule: Pick<Vehicle, 'id' | 'immatriculation' | 'marque' | 'modele' | 'categorie' | 'statut' | 'kilometrage' | 'prixJournalier' | 'imageUrl'>;
}

export type AvailableVehicle = Pick<Vehicle,
  'id' | 'immatriculation' | 'marque' | 'modele' | 'categorie' | 'statut' | 'kilometrage' | 'prixJournalier' | 'imageUrl'>;

export interface Eligibility {
  eligible: boolean;
  age: number;
  permisValide: boolean;
  raison: string;
}

export interface PriceSimulation {
  jours: number;
  prixJournalier: number;
  remise: number;
  montantTotal: number;
}

@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);
  readonly baseUrl = '/api';
  private readonly carPhotos = [
    '/cars/photo-1492144534655-ae79c964c9d7.jpg',
    '/cars/photo-1503376780353-7e6692767b70.jpg',
    '/cars/photo-1552519507-da3b142c6e3d.jpg',
    '/cars/photo-1502877338535-766e1452684a.jpg',
    '/cars/photo-1519641471654-76ce0107ad1b.jpg'
  ];

  vehiclePhoto(vehicle: Vehicle): string {
    const provided = vehicle.imageUrl?.trim();
    if (provided && !provided.includes('placehold.co')) return provided;

    const brand = vehicle.marque.toLowerCase();
    const category = vehicle.categorie.toLowerCase();
    const model = vehicle.modele.toLowerCase();
    const exactModelPhotos: Record<string, string> = {
      'renault clio': '/cars/renault-clio.jpg',
      'peugeot 208': '/cars/peugeot-208.jpg',
      'volkswagen golf': '/cars/volkswagen-golf.jpg',
      'toyota yaris': '/cars/toyota-yaris-hybrid.jpg',
      'hyundai tucson': '/cars/hyundai-tucson.jpg',
      'kia sportage': '/cars/kia-sportage.jpg',
      'mercedes classe c': '/cars/mercedes-classe-c.jpg',
      'dacia sandero': '/cars/dacia-sandero.jpg'
    };
    const exactMatch = Object.entries(exactModelPhotos).find(([name]) => {
      const [knownBrand, knownModel] = name.split(' ');
      return brand.includes(knownBrand) && model.includes(knownModel);
    });
    if (exactMatch) return exactMatch[1];

    const makePhotos: Record<string, number> = {
      audi: 1, bmw: 1, dacia: 0, ford: 2, honda: 3, hyundai: 4, kia: 4,
      lexus: 1, mazda: 2, mercedes: 1, nissan: 4, peugeot: 3, porsche: 1,
      renault: 0, skoda: 3, tesla: 2, toyota: 3, volkswagen: 2, volvo: 4
    };
    const imageIndex = makePhotos[brand]
      ?? (/mercedes|bmw|audi|porsche|lexus|jaguar|volvo/.test(brand)
      ? 1
      : /suv|4x4/.test(category)
        ? 4
        : /electrique|hybride/.test(vehicle.carburant.toLowerCase())
          ? 2
          : /berline/.test(category)
            ? 3
            : this.stablePhotoIndex(brand + vehicle.modele));
    return this.carPhotos[imageIndex];
  }

  private stablePhotoIndex(value: string): number {
    return [...value].reduce((sum, char) => sum + char.charCodeAt(0), 0) % this.carPhotos.length;
  }

  getVehicles(params: Record<string, string> = {}) {
    return this.http.get<Vehicle[]>(`${this.baseUrl}/vehicules`, { params });
  }
  getVehicle(id: number) { return this.http.get<Vehicle>(`${this.baseUrl}/vehicules/${id}`); }
  createVehicle(body: Partial<Vehicle>) { return this.http.post<Vehicle>(`${this.baseUrl}/vehicules`, body); }
  updateVehicle(id: number, body: Partial<Vehicle>) { return this.http.put<Vehicle>(`${this.baseUrl}/vehicules/${id}`, body); }
  deleteVehicle(id: number) { return this.http.delete(`${this.baseUrl}/vehicules/${id}`); }

  getClients(search = '') {
    return this.http.get<Client[]>(`${this.baseUrl}/clients${search ? '?recherche=' + encodeURIComponent(search) : ''}`);
  }
  getClient(id: number) { return this.http.get<Client>(`${this.baseUrl}/clients/${id}`); }
  getEligibility(id: number, dateFin?: string) {
    const query = dateFin ? `?dateFin=${encodeURIComponent(dateFin)}` : '';
    return this.http.get<Eligibility>(`${this.baseUrl}/clients/${id}/eligibilite${query}`);
  }
  createClient(body: Partial<Client>) { return this.http.post<Client>(`${this.baseUrl}/clients`, body); }

  getLocations(params: Record<string, string> = {}) {
    return this.http.get<PageResponse<Location>>(`${this.baseUrl}/locations`, { params });
  }
  getClientLocations(clientId: number) {
    return this.getLocations({ clientId: String(clientId), page: '0', size: '100' });
  }
  getLocation(id: number) { return this.http.get<LocationDetail>(`${this.baseUrl}/locations/${id}`); }
  getStats() { return this.http.get<Stats>(`${this.baseUrl}/locations/statistiques`); }
  getAvailableVehicles(debut: string, fin: string) {
    return this.http.get<AvailableVehicle[]>(`${this.baseUrl}/locations/disponibilite?dateDebut=${encodeURIComponent(debut)}&dateFin=${encodeURIComponent(fin)}`);
  }
  simulate(body: { clientId: number; vehiculeId: number; dateDebut: string; dateFinPrevue: string }) {
    return this.http.post<PriceSimulation>(`${this.baseUrl}/locations/simulation`, body);
  }
  createLocation(body: { clientId: number; vehiculeId: number; dateDebut: string; dateFinPrevue: string }) {
    return this.http.post<Location>(`${this.baseUrl}/locations`, body);
  }
  startLocation(id: number) { return this.http.patch<Location>(`${this.baseUrl}/locations/${id}/depart`, {}); }
  cancelLocation(id: number) { return this.http.patch<Location>(`${this.baseUrl}/locations/${id}/annulation`, {}); }
  returnLocation(id: number, body: { kmRetour: number; dateRetour?: string }) {
    return this.http.patch<Location>(`${this.baseUrl}/locations/${id}/retour`, body);
  }
}
