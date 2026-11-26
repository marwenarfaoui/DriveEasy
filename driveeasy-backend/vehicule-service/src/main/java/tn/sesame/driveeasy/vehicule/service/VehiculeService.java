package tn.sesame.driveeasy.vehicule.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import org.springframework.stereotype.Service;
import tn.sesame.driveeasy.vehicule.config.VehiculeProperties;
import tn.sesame.driveeasy.vehicule.dto.StatutRequest;
import tn.sesame.driveeasy.vehicule.dto.VehiculeRequest;
import tn.sesame.driveeasy.vehicule.exception.BadRequestException;
import tn.sesame.driveeasy.vehicule.exception.ConflictException;
import tn.sesame.driveeasy.vehicule.exception.NotFoundException;
import tn.sesame.driveeasy.vehicule.model.Boite;
import tn.sesame.driveeasy.vehicule.model.CategorieVehicule;
import tn.sesame.driveeasy.vehicule.model.Carburant;
import tn.sesame.driveeasy.vehicule.model.StatutVehicule;
import tn.sesame.driveeasy.vehicule.model.Vehicule;
import tn.sesame.driveeasy.vehicule.repository.VehiculeRepository;

/** Règles de gestion du parc automobile. Les méthodes qui écrivent sont synchronisées (stockage en RAM). */
@Service
public class VehiculeService {

    private final VehiculeRepository repository;
    private final VehiculeProperties props;

    public VehiculeService(VehiculeRepository repository, VehiculeProperties props) {
        this.repository = repository;
        this.props = props;
    }

    public List<Vehicule> lister(CategorieVehicule categorie, Carburant carburant, StatutVehicule statut, BigDecimal prixMax) {
        return repository.findAll().stream()
                .filter(v -> categorie == null || v.getCategorie() == categorie)
                .filter(v -> carburant == null || v.getCarburant() == carburant)
                .filter(v -> statut == null || v.getStatut() == statut)
                .filter(v -> prixMax == null || v.getPrixJournalier().compareTo(prixMax) <= 0)
                .toList();
    }

    public Vehicule trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Véhicule introuvable : id=" + id));
    }

    public synchronized Vehicule creer(VehiculeRequest r) {
        verifier(r, null);
        Vehicule v = new Vehicule();
        appliquer(v, r);
        return repository.save(v);
    }

    public synchronized Vehicule modifier(Long id, VehiculeRequest r) {
        Vehicule v = trouver(id);
        verifier(r, id);
        appliquer(v, r);
        return repository.save(v);
    }

    /** Suppression refusée (409) si le véhicule est actuellement loué. */
    public synchronized void supprimer(Long id) {
        Vehicule v = trouver(id);
        if (v.getStatut() == StatutVehicule.LOUE) {
            throw new ConflictException("Suppression impossible : le véhicule est actuellement loué");
        }
        repository.deleteById(id);
    }

    /**
     * Changement de statut (utilisé par location-service).
     * Passer à LOUE n'est possible que depuis DISPONIBLE : un véhicule LOUE ou en MAINTENANCE ne peut pas être loué.
     */
    public synchronized Vehicule changerStatut(Long id, StatutRequest r) {
        Vehicule v = trouver(id);
        if (r.statut() == StatutVehicule.LOUE && v.getStatut() != StatutVehicule.DISPONIBLE) {
            throw new ConflictException("Le véhicule n'est pas disponible (statut actuel : " + v.getStatut() + ")");
        }
        if (r.kilometrage() != null) {
            if (r.kilometrage() < v.getKilometrage()) {
                throw new BadRequestException("Le kilométrage ne peut pas diminuer (" + v.getKilometrage() + " km actuellement)");
            }
            v.setKilometrage(r.kilometrage());
        }
        v.setStatut(r.statut());
        return repository.save(v);
    }

    /** Véhicules disponibles (statut DISPONIBLE) ; location-service retire ensuite ceux déjà réservés sur la période. */
    public List<Vehicule> disponibles(LocalDate dateDebut, LocalDate dateFin) {
        if (!dateFin.isAfter(dateDebut)) {
            throw new BadRequestException("dateFin doit être postérieure à dateDebut");
        }
        return repository.findAll().stream().filter(v -> v.getStatut() == StatutVehicule.DISPONIBLE).toList();
    }

    private void verifier(VehiculeRequest r, Long excludeId) {
        int anneeCourante = Year.now().getValue();
        if (r.annee() > anneeCourante || r.annee() < props.anneeMinimum()) {
            throw new BadRequestException("Année incohérente : doit être entre " + props.anneeMinimum() + " et " + anneeCourante);
        }
        if (repository.existsByImmatriculation(r.immatriculation(), excludeId)) {
            throw new ConflictException("Immatriculation déjà utilisée : " + r.immatriculation());
        }
    }

    private void appliquer(Vehicule v, VehiculeRequest r) {
        v.setImmatriculation(r.immatriculation().trim());
        v.setMarque(r.marque());
        v.setModele(r.modele());
        v.setAnnee(r.annee());
        v.setCouleur(r.couleur());
        v.setCarburant(r.carburant());
        v.setBoite(r.boite());
        v.setCategorie(r.categorie());
        v.setNbPlaces(r.nbPlaces());
        v.setKilometrage(r.kilometrage());
        v.setPrixJournalier(r.prixJournalier());
        v.setImageUrl(r.imageUrl());
        if (r.statut() != null) {
            v.setStatut(r.statut());
        } else if (v.getStatut() == null) {
            v.setStatut(StatutVehicule.DISPONIBLE);
        }
    }
}
