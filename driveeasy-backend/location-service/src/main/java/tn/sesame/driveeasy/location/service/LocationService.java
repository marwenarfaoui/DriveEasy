package tn.sesame.driveeasy.location.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.sesame.driveeasy.location.config.LocationProperties;
import tn.sesame.driveeasy.location.dto.*;
import tn.sesame.driveeasy.location.exception.BadRequestException;
import tn.sesame.driveeasy.location.exception.ConflictException;
import tn.sesame.driveeasy.location.exception.ExternalServiceException;
import tn.sesame.driveeasy.location.exception.NotFoundException;
import tn.sesame.driveeasy.location.model.Location;
import tn.sesame.driveeasy.location.model.StatutLocation;
import tn.sesame.driveeasy.location.remote.ClientApi;
import tn.sesame.driveeasy.location.remote.ClientDto;
import tn.sesame.driveeasy.location.remote.EligibiliteDto;
import tn.sesame.driveeasy.location.remote.VehiculeApi;
import tn.sesame.driveeasy.location.remote.VehiculeDto;
import tn.sesame.driveeasy.location.repository.LocationRepository;

/**
 * Cycle de vie d'une location : réservation -> départ -> retour (ou annulation).
 *
 * Cohérence distribuée : pour chaque transition, on appelle D'ABORD l'autre service ; si l'appel échoue,
 * une exception est levée et AUCUN changement local n'est enregistré (rien à compenser).
 * La mise à jour de la catégorie du client après un retour est "best effort" : son échec n'annule pas le retour.
 */
@Service
public class LocationService {

    private static final Logger log = LoggerFactory.getLogger(LocationService.class);

    private final LocationRepository repository;
    private final ClientApi clientApi;
    private final VehiculeApi vehiculeApi;
    private final LocationProperties props;

    public LocationService(LocationRepository repository, ClientApi clientApi, VehiculeApi vehiculeApi,
                           LocationProperties props) {
        this.repository = repository;
        this.clientApi = clientApi;
        this.vehiculeApi = vehiculeApi;
        this.props = props;
    }

    // ------------------------------------------------------------------ consultation

    public PageResponse<LocationResponse> lister(StatutLocation statut, Long clientId, Long vehiculeId,
                                                 LocalDate dateDebut, LocalDate dateFin, int page, int size) {
        List<LocationResponse> filtrees = repository.findAll().stream()
                .filter(l -> statut == null || l.getStatut() == statut)
                .filter(l -> clientId == null || l.getClientId().equals(clientId))
                .filter(l -> vehiculeId == null || l.getVehiculeId().equals(vehiculeId))
                .filter(l -> dateDebut == null || !l.getDateFinPrevue().isBefore(dateDebut))
                .filter(l -> dateFin == null || !l.getDateDebut().isAfter(dateFin))
                .sorted(Comparator.comparing(Location::getId).reversed())
                .map(LocationResponse::from)
                .toList();
        return PageResponse.of(filtrees, page, size);
    }

    public Location trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Location introuvable : id=" + id));
    }

    /** Détail enrichi : agrège le client et le véhicule depuis les 2 autres services. */
    public LocationDetailResponse detail(Long id) {
        Location l = trouver(id);
        return new LocationDetailResponse(LocationResponse.from(l), clientApi.get(l.getClientId()),
                vehiculeApi.get(l.getVehiculeId()));
    }

    public boolean clientALocationActive(Long clientId) {
        return repository.findAll().stream().anyMatch(l -> l.getClientId().equals(clientId)
                && (l.getStatut() == StatutLocation.RESERVEE || l.getStatut() == StatutLocation.EN_COURS));
    }

    /** Véhicules DISPONIBLES (vehicule-service) qui ne sont pas déjà réservés sur la période. */
    public List<VehiculeDto> vehiculesDisponibles(LocalDate debut, LocalDate fin) {
        return vehiculeApi.disponibles(debut, fin).stream()
                .filter(v -> !repository.existsOverlap(v.id(), debut, fin))
                .toList();
    }

    // ------------------------------------------------------------------ prix

    public SimulationResponse simuler(LocationRequest r) {
        validerDates(r.dateDebut(), r.dateFinPrevue());
        return calculer(clientApi.get(r.clientId()), vehiculeApi.get(r.vehiculeId()), r);
    }

    private SimulationResponse calculer(ClientDto client, VehiculeDto vehicule, LocationRequest r) {
        BigDecimal remise = props.remise(client.categorieClient());
        long jours = PriceCalculator.jours(r.dateDebut(), r.dateFinPrevue());
        BigDecimal montant = PriceCalculator.montant(jours, vehicule.prixJournalier(), remise);
        return new SimulationResponse(jours, vehicule.prixJournalier(), remise, montant);
    }

    // ------------------------------------------------------------------ cycle de vie

    /** Réservation : client éligible + véhicule disponible et libre sur la période (appels inter-services). */
    public synchronized LocationResponse creer(LocationRequest r) {
        validerDates(r.dateDebut(), r.dateFinPrevue());

        EligibiliteDto eligibilite = clientApi.eligibilite(r.clientId(), r.dateFinPrevue());
        if (!eligibilite.eligible()) {
            throw new ConflictException("Client non éligible : " + eligibilite.raison());
        }
        ClientDto client = clientApi.get(r.clientId());
        VehiculeDto vehicule = vehiculeApi.get(r.vehiculeId());
        if (!"DISPONIBLE".equals(vehicule.statut())) {
            throw new ConflictException("Véhicule non réservable (statut : " + vehicule.statut() + ")");
        }
        if (repository.existsOverlap(r.vehiculeId(), r.dateDebut(), r.dateFinPrevue())) {
            throw new ConflictException("Véhicule déjà réservé sur cette période");
        }

        SimulationResponse prix = calculer(client, vehicule, r);
        Location l = Location.builder()
                .clientId(r.clientId()).vehiculeId(r.vehiculeId())
                .dateDebut(r.dateDebut()).dateFinPrevue(r.dateFinPrevue())
                .prixJournalierApplique(prix.prixJournalier())
                .remiseFidelite(prix.remise())
                .montantTotal(prix.montantTotal())
                .penalite(BigDecimal.ZERO)
                .statut(StatutLocation.RESERVEE)
                .dateCreation(LocalDate.now())
                .build();
        return LocationResponse.from(repository.save(l));
    }

    /** Départ : le véhicule passe à LOUE (PATCH vers vehicule-service) puis la location passe EN_COURS. */
    public synchronized LocationResponse demarrer(Long id) {
        Location l = trouver(id);
        if (l.getStatut() != StatutLocation.RESERVEE) {
            throw new ConflictException("Seule une location RESERVEE peut démarrer (statut actuel : " + l.getStatut() + ")");
        }
        VehiculeDto vehicule = vehiculeApi.get(l.getVehiculeId());
        vehiculeApi.changerStatut(l.getVehiculeId(), "LOUE", null);   // si échec : exception, rien n'est modifié ici
        l.setKmDepart(vehicule.kilometrage());
        l.setStatut(StatutLocation.EN_COURS);
        try {
            return LocationResponse.from(repository.save(l));
        } catch (RuntimeException e) {
            try {
                vehiculeApi.changerStatut(l.getVehiculeId(), "DISPONIBLE", vehicule.kilometrage());
            } catch (RuntimeException compensationFailure) {
                log.error("Compensation du départ impossible pour le véhicule {}", l.getVehiculeId(),
                        compensationFailure);
            }
            throw e;
        }
    }

    /** Retour : véhicule DISPONIBLE + kilométrage, calcul final et pénalité de retard, mise à jour de la fidélité. */
    public synchronized LocationResponse retourner(Long id, RetourRequest r) {
        Location l = trouver(id);
        if (l.getStatut() != StatutLocation.EN_COURS) {
            throw new ConflictException("Seule une location EN_COURS peut être terminée (statut actuel : " + l.getStatut() + ")");
        }
        LocalDate dateRetour = r.dateRetour() != null ? r.dateRetour() : LocalDate.now();
        if (dateRetour.isBefore(l.getDateDebut())) {
            throw new BadRequestException("La date de retour ne peut pas précéder la date de début");
        }
        if (l.getKmDepart() != null && r.kmRetour() < l.getKmDepart()) {
            throw new BadRequestException("kmRetour (" + r.kmRetour() + ") inférieur au kmDepart (" + l.getKmDepart() + ")");
        }

        vehiculeApi.changerStatut(l.getVehiculeId(), "DISPONIBLE", r.kmRetour());   // d'abord l'appel distant

        try {
            long joursPrevus = PriceCalculator.jours(l.getDateDebut(), l.getDateFinPrevue());
            long joursRetard = Math.max(0, ChronoUnit.DAYS.between(l.getDateFinPrevue(), dateRetour));
            BigDecimal penalite = PriceCalculator.penalite(joursRetard, l.getPrixJournalierApplique(),
                    props.penaliteMultiplicateur());
            BigDecimal base = PriceCalculator.montant(joursPrevus, l.getPrixJournalierApplique(),
                    l.getRemiseFidelite());

            l.setDateRetourEffectif(dateRetour);
            l.setKmRetour(r.kmRetour());
            l.setPenalite(penalite);
            l.setMontantTotal(base.add(penalite));
            l.setStatut(StatutLocation.TERMINEE);
            Location sauvegardee = repository.save(l);

            mettreAJourFidelite(sauvegardee.getClientId());
            return LocationResponse.from(sauvegardee);
        } catch (RuntimeException e) {
            try {
                vehiculeApi.changerStatut(l.getVehiculeId(), "LOUE", null);
            } catch (RuntimeException compensationFailure) {
                log.error("Compensation du retour impossible pour le véhicule {}", l.getVehiculeId(),
                        compensationFailure);
            }
            throw e;
        }
    }

    /** Annulation : uniquement une réservation (le véhicule n'avait pas encore changé de statut). */
    public synchronized LocationResponse annuler(Long id) {
        Location l = trouver(id);
        if (l.getStatut() != StatutLocation.RESERVEE) {
            throw new ConflictException("Seule une location RESERVEE peut être annulée (statut actuel : " + l.getStatut() + ")");
        }
        l.setStatut(StatutLocation.ANNULEE);
        return LocationResponse.from(repository.save(l));
    }

    /** FIDELE à partir de 5 locations terminées, VIP à partir de 15 (jamais de rétrogradation). */
    private void mettreAJourFidelite(Long clientId) {
        try {
            long terminees = repository.findAll().stream()
                    .filter(l -> l.getClientId().equals(clientId) && l.getStatut() == StatutLocation.TERMINEE).count();
            String cible = terminees >= props.seuilVip() ? "VIP" : terminees >= props.seuilFidele() ? "FIDELE" : null;
            if (cible == null) return;
            String actuelle = clientApi.get(clientId).categorieClient();
            if (rang(cible) > rang(actuelle)) {
                clientApi.changerCategorie(clientId, cible);
            }
        } catch (RuntimeException e) {
            log.warn("Mise à jour de la catégorie du client {} impossible : {}", clientId, e.getMessage());
        }
    }

    private int rang(String categorie) {
        return "VIP".equals(categorie) ? 2 : "FIDELE".equals(categorie) ? 1 : 0;
    }

    // ------------------------------------------------------------------ statistiques

    public StatistiquesResponse statistiques() {
        List<Location> toutes = repository.findAll();
        YearMonth moisCourant = YearMonth.now();

        BigDecimal ca = toutes.stream().filter(l -> l.getStatut() == StatutLocation.TERMINEE)
                .map(Location::getMontantTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal caMois = toutes.stream()
                .filter(l -> l.getStatut() == StatutLocation.TERMINEE && l.getDateRetourEffectif() != null
                        && YearMonth.from(l.getDateRetourEffectif()).equals(moisCourant))
                .map(Location::getMontantTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Long> parStatut = new LinkedHashMap<>();
        for (StatutLocation s : StatutLocation.values()) {
            parStatut.put(s.name(), toutes.stream().filter(l -> l.getStatut() == s).count());
        }

        // Libellés des véhicules + taux d'occupation (si vehicule-service est indisponible : stats partielles)
        Map<Long, String> libelles = new HashMap<>();
        int totalVehicules = 0;
        try {
            List<VehiculeDto> vehicules = vehiculeApi.lister();
            totalVehicules = vehicules.size();
            vehicules.forEach(v -> libelles.put(v.id(), v.marque() + " " + v.modele()));
        } catch (ExternalServiceException e) {
            log.warn("Statistiques partielles : {}", e.getMessage());
        }
        long vehiculesEnCours = toutes.stream().filter(l -> l.getStatut() == StatutLocation.EN_COURS)
                .map(Location::getVehiculeId).distinct().count();
        double taux = totalVehicules == 0 ? 0 : Math.round(vehiculesEnCours * 1000.0 / totalVehicules) / 10.0;

        List<StatistiquesResponse.TopVehicule> top = toutes.stream()
                .filter(l -> l.getStatut() != StatutLocation.ANNULEE)
                .collect(Collectors.groupingBy(Location::getVehiculeId, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> new StatistiquesResponse.TopVehicule(e.getKey(),
                        libelles.getOrDefault(e.getKey(), "Véhicule #" + e.getKey()), e.getValue()))
                .toList();

        return new StatistiquesResponse(ca, caMois, taux, parStatut, top);
    }

    // ------------------------------------------------------------------ utilitaires

    private void validerDates(LocalDate debut, LocalDate fin) {
        if (!fin.isAfter(debut)) {
            throw new BadRequestException("dateFinPrevue doit être postérieure à dateDebut");
        }
        if (debut.isBefore(LocalDate.now())) {
            throw new BadRequestException("dateDebut ne peut pas être dans le passé");
        }
    }
}
