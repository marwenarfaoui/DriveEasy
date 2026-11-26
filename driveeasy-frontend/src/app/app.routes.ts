import { Routes } from '@angular/router';
import { Dashboard } from './pages/dashboard/dashboard';
import { Vehicles } from './pages/vehicles/vehicles';
import { VehicleForm } from './pages/vehicle-form/vehicle-form';
import { Clients } from './pages/clients/clients';
import { ClientDetail } from './pages/client-detail/client-detail';
import { LocationNew } from './pages/location-new/location-new';
import { Locations } from './pages/locations/locations';
import { LocationReturn } from './pages/location-return/location-return';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: 'dashboard', component: Dashboard },
  { path: 'vehicules', component: Vehicles },
  { path: 'vehicules/new', component: VehicleForm },
  { path: 'vehicules/:id/edit', component: VehicleForm },
  { path: 'clients', component: Clients },
  { path: 'clients/:id', component: ClientDetail },
  { path: 'locations/new', component: LocationNew },
  { path: 'locations', component: Locations },
  { path: 'locations/:id/retour', component: LocationReturn },
  { path: '**', redirectTo: 'dashboard' }
];
