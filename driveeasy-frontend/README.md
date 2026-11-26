# DriveEasy Frontend

Application Angular 22 standalone pour l'agence de location DriveEasy.

## Prérequis

- Node.js 22.22.3 ou version ultérieure compatible Angular 22
- npm 10+
- Backend démarré sur `http://localhost:8080`

## Installation

```powershell
cd driveeasy-frontend
npm install
```

## Lancement

```powershell
npm start
```

Ouvrir `http://localhost:4200`.

Le fichier [proxy.conf.json](proxy.conf.json) redirige `/api` vers la passerelle `http://localhost:8080`. Le frontend ne communique donc jamais directement avec les microservices.

## Build de production

```powershell
npm run build
```

Les fichiers sont générés dans `dist/driveeasy-frontend`.

## Pages

- `/dashboard` : disponibilité de la flotte, revenus, locations en cours, occupation et graphiques de statut / véhicules populaires
- `/vehicules` : catalogue avec filtres, tri et pagination
- `/vehicules/new` : formulaire réactif validé pour créer un véhicule
- `/vehicules/:id/edit` : modification d'un véhicule
- `/clients` : recherche, création, pagination, catégories et alertes de permis expiré
- `/clients/:id` : fiche client, éligibilité et historique des locations
- `/locations/new` : assistant en trois étapes avec vérification d'éligibilité, disponibilité et simulation
- `/locations` : filtre par statut/période, pagination, départ, annulation et accès au retour
- `/locations/:id/retour` : saisie du kilométrage, calcul final et reçu imprimable

## Photos de véhicules

Les photos du catalogue sont intégrées localement dans `public/cars`. Les véhicules du jeu de données utilisent une photo correspondant à leur modèle et à leur génération. Les autres véhicules peuvent garder une URL d'image personnalisée ou utiliser une image illustrative de catégorie. Les fichiers sont crédités et licenciés dans [public/cars/credits.md](public/cars/credits.md).
