# DriveEasy – Backend (microservices Spring Boot / Spring Cloud)

Projet individuel – Licence Informatique et Multimédia (LIM3 B/C) – Module Développement d'applications web et multimédia.

## Description
Plateforme de location de véhicules en architecture microservices : parc automobile, clients, cycle de vie complet des locations (réservation, départ, retour, annulation), calcul automatique du prix (remises fidélité, pénalités de retard) et indicateurs.
Les données sont stockées **uniquement en RAM** (aucune base de données, conformément au cahier des charges) et un jeu de données de démonstration est chargé au démarrage.

## Architecture

| Composant | Technologie | Port |
|---|---|---|
| service-registry | Eureka Server | 8761 |
| config-server | Spring Cloud Config (dossier `config-repo`) | 8888 |
| vehicule-service | Spring Boot Web | 8081 |
| client-service | Spring Boot Web | 8082 |
| location-service | Spring Boot Web (appelle vehicule-service et client-service) | 8083 |
| api-gateway | Spring Cloud Gateway (point d'entrée unique) | 8080 |
| Zipkin | Docker `openzipkin/zipkin` | 9411 |

## Prérequis
JDK 21, Maven 3.9+, Docker (pour Zipkin), Git.

## Installation
```bash
mvn clean install -DskipTests     # compile les 6 modules depuis la racine
```

## Lancement de Zipkin (Windows)

Installer et démarrer Docker Desktop, puis dans PowerShell, depuis la racine du backend :
```powershell
docker compose up -d zipkin
docker compose ps
```
Ouvrir http://localhost:9411. Le conteneur redémarre automatiquement après un redémarrage de Docker. Pour l'arrêter :
```powershell
docker compose stop zipkin
```
Les quatre services concernés embarquent Micrometer Tracing/Brave et envoient les traces à Zipkin sur `http://localhost:9411/api/v2/spans`. L'échantillonnage est à 100 % en développement. Une fois les services démarrés, générer des requêtes depuis l'application ou `api-tests.http`, puis consulter **Run Query** dans Zipkin.

## Lancement du backend (un terminal par composant, dans cet ordre)
```bash
cd service-registry && mvn spring-boot:run    # 1. Eureka  -> http://localhost:8761
cd config-server    && mvn spring-boot:run    # 2. Config Server (lancer depuis son dossier : lit ../config-repo)
cd vehicule-service && mvn spring-boot:run    # 3. services métier (3 terminaux)
cd client-service   && mvn spring-boot:run
cd location-service && mvn spring-boot:run
cd api-gateway      && mvn spring-boot:run    # 4. Gateway
```
Attendre ~30 s puis vérifier sur http://localhost:8761 que les 5 instances (CONFIG-SERVER, VEHICULE-SERVICE, CLIENT-SERVICE, LOCATION-SERVICE, API-GATEWAY) sont `UP`.
Raccourci Linux/macOS : `./run-all.sh` (logs dans `logs/`, arrêt avec `./stop-all.sh`).

## Frontend Angular 22
Le frontend est dans le dossier voisin `../driveeasy-frontend`. Démarrer d'abord les services backend ci-dessus, puis dans un autre terminal :
```powershell
cd ..\driveeasy-frontend
npm install
npm start
```
Ouvrir http://localhost:4200. Le proxy Angular transfère `/api/**` vers la gateway sur le port 8080. Les photos de véhicules sont intégrées localement au frontend et sont illustratives.

## Configuration centralisée (GitHub)
Le Config Server lit par défaut le dossier local `config-repo/` (profil `native`). Pour l'externaliser sur GitHub :
1. créer un dépôt `driveeasy-config` contenant le contenu de `config-repo/` (à la racine) ;
2. définir `DRIVEEASY_CONFIG_REPO_URI` avec l'URL HTTPS du dépôt ;
3. lancer le Config Server avec `mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=git`.

Propriétés externalisées : port, paramètres Eureka, paramètres Zipkin (échantillonnage 1.0), Actuator, propriétés métier (année minimale, âge minimum 21 ans, remises 5 % / 10 %, seuils 5 / 15 locations, multiplicateur de pénalité 1,5).
> Il n'y a pas de `datasource` : le stockage en RAM est imposé et les bases de données sont interdites.

## API (tout passe par la gateway : http://localhost:8080)
- `/api/vehicules/**` → vehicule-service : CRUD, filtres (`categorie`, `carburant`, `statut`, `prixMax`), `PATCH /{id}/statut`, `GET /disponibles?dateDebut&dateFin`
- `/api/clients/**` → client-service : CRUD, recherche (`recherche=`), `GET /{id}/eligibilite`, `PATCH /{id}/categorie`
- `/api/locations/**` → location-service : liste paginée filtrable, détail enrichi, `POST` réservation, `POST /simulation`, `PATCH /{id}/depart|retour|annulation`, `GET /statistiques`, `GET /disponibilite?dateDebut&dateFin`

Des exemples prêts à l'emploi sont dans `api-tests.http` (IntelliJ / VS Code REST Client). Documentation Actuator : `/actuator/health` et `/actuator/info` sur chaque service.

Codes HTTP : 200, 201, 204, 400 (validation), 404, 409 (conflit métier), 500, et 503 si un autre microservice est injoignable.

## Règles de gestion implémentées
- Prix = jours × prix journalier − remise fidélité (FIDELE 5 %, VIP 10 %).
- Pénalité de retard = 1,5 × prix journalier appliqué × jours de retard.
- Réservation : client éligible (≥ 21 ans, permis valide jusqu'à la fin de la location) et véhicule DISPONIBLE sans chevauchement de période.
- Départ : véhicule → LOUE. Retour : véhicule → DISPONIBLE (+ kilométrage), calcul final, passage FIDELE (5 terminées) / VIP (15).
- Cohérence inter-services : l'appel distant est fait **avant** toute modification locale ; en cas d'échec rien n'est enregistré (409/503).

## Jeux de données de démonstration
Véhicules ids 1 à 8 (le n°8 est en MAINTENANCE). Clients : 1 STANDARD, 2 FIDELE, 3 VIP, 4 trop jeune (19 ans, non éligible), 5 permis expiré (non éligible).

## Tests
`mvn test` (tests unitaires du calcul de prix dans location-service). Les scénarios fonctionnels se rejouent avec `api-tests.http`.

## Captures à insérer (rapport)
Dashboard Eureka avec toutes les instances, requêtes Postman, traces Zipkin (gateway → location-service → vehicule-service / client-service) avec analyse des temps.
