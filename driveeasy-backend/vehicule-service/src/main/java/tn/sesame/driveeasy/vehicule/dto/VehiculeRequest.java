package tn.sesame.driveeasy.vehicule.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import tn.sesame.driveeasy.vehicule.model.Boite;
import tn.sesame.driveeasy.vehicule.model.CategorieVehicule;
import tn.sesame.driveeasy.vehicule.model.Carburant;
import tn.sesame.driveeasy.vehicule.model.StatutVehicule;

/** Objet reçu en POST / PUT. La cohérence de l'année est vérifiée dans le service. */
public record VehiculeRequest(
        @NotBlank String immatriculation,
        @NotBlank String marque,
        @NotBlank String modele,
        @NotNull Integer annee,
        String couleur,
        @NotNull Carburant carburant,
        @NotNull Boite boite,
        @NotNull CategorieVehicule categorie,
        @NotNull @Min(1) @Max(9) Integer nbPlaces,
        @NotNull @PositiveOrZero Integer kilometrage,
        @NotNull @Positive BigDecimal prixJournalier,
        StatutVehicule statut,
        String imageUrl) {}
