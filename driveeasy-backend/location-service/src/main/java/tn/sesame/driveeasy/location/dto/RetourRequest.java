package tn.sesame.driveeasy.location.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

/** Corps de PATCH /locations/{id}/retour (dateRetour optionnelle : aujourd'hui par défaut). */
public record RetourRequest(@NotNull @PositiveOrZero Integer kmRetour, LocalDate dateRetour) {}
