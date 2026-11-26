package tn.sesame.driveeasy.location.dto;

import java.math.BigDecimal;

/** Détail du calcul du prix : jours x prix journalier - remise fidélité. */
public record SimulationResponse(long jours, BigDecimal prixJournalier, BigDecimal remise,
                                 BigDecimal montantTotal) {}
