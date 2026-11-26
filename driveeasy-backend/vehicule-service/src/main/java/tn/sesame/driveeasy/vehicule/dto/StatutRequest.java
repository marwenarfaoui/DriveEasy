package tn.sesame.driveeasy.vehicule.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import tn.sesame.driveeasy.vehicule.model.StatutVehicule;

/** Corps du PATCH /vehicules/{id}/statut (kilométrage optionnel : renseigné au retour). */
public record StatutRequest(@NotNull StatutVehicule statut, @PositiveOrZero Integer kilometrage) {}
