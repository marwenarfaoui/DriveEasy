package tn.sesame.driveeasy.location.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** Corps de POST /locations et POST /locations/simulation. */
public record LocationRequest(@NotNull Long clientId, @NotNull Long vehiculeId,
                              @NotNull LocalDate dateDebut, @NotNull LocalDate dateFinPrevue) {}
