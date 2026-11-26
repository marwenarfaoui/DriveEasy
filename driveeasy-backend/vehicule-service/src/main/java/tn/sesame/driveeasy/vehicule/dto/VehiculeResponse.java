package tn.sesame.driveeasy.vehicule.dto;

import java.math.BigDecimal;
import tn.sesame.driveeasy.vehicule.model.Boite;
import tn.sesame.driveeasy.vehicule.model.CategorieVehicule;
import tn.sesame.driveeasy.vehicule.model.Carburant;
import tn.sesame.driveeasy.vehicule.model.StatutVehicule;
import tn.sesame.driveeasy.vehicule.model.Vehicule;

/** Objet renvoyé aux clients de l'API. */
public record VehiculeResponse(Long id, String immatriculation, String marque, String modele, Integer annee,
                               String couleur, Carburant carburant, Boite boite, CategorieVehicule categorie,
                               Integer nbPlaces, Integer kilometrage, BigDecimal prixJournalier,
                               StatutVehicule statut, String imageUrl) {

    public static VehiculeResponse from(Vehicule v) {
        return new VehiculeResponse(v.getId(), v.getImmatriculation(), v.getMarque(), v.getModele(), v.getAnnee(),
                v.getCouleur(), v.getCarburant(), v.getBoite(), v.getCategorie(), v.getNbPlaces(),
                v.getKilometrage(), v.getPrixJournalier(), v.getStatut(), v.getImageUrl());
    }
}
