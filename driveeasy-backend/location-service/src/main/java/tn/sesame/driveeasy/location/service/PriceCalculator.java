package tn.sesame.driveeasy.location.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Calculs de prix purs (sans dépendance Spring) : faciles à tester unitairement. */
public final class PriceCalculator {

    private PriceCalculator() {}

    /** Nombre de jours facturés (minimum 1). */
    public static long jours(LocalDate debut, LocalDate fin) {
        return Math.max(1, ChronoUnit.DAYS.between(debut, fin));
    }

    /** montant = jours x prix journalier x (1 - remise). */
    public static BigDecimal montant(long jours, BigDecimal prixJournalier, BigDecimal remise) {
        return prixJournalier
                .multiply(BigDecimal.valueOf(jours))
                .multiply(BigDecimal.ONE.subtract(remise))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** pénalité = multiplicateur (1,5) x prix journalier x jours de retard. */
    public static BigDecimal penalite(long joursRetard, BigDecimal prixJournalier, BigDecimal multiplicateur) {
        return prixJournalier
                .multiply(multiplicateur)
                .multiply(BigDecimal.valueOf(joursRetard))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
