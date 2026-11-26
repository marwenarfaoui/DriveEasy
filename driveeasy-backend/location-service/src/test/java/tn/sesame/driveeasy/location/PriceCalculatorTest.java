package tn.sesame.driveeasy.location;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import tn.sesame.driveeasy.location.service.PriceCalculator;

class PriceCalculatorTest {

    @Test
    void auMoinsUnJourFacture() {
        LocalDate d = LocalDate.of(2026, 12, 1);
        assertEquals(1, PriceCalculator.jours(d, d));
        assertEquals(3, PriceCalculator.jours(d, d.plusDays(3)));
    }

    @Test
    void montantAvecRemiseFidele() {
        // 3 jours x 100 x (1 - 0,05) = 285,00
        BigDecimal m = PriceCalculator.montant(3, new BigDecimal("100"), new BigDecimal("0.05"));
        assertEquals(0, new BigDecimal("285.00").compareTo(m));
    }

    @Test
    void montantSansRemise() {
        BigDecimal m = PriceCalculator.montant(2, new BigDecimal("120.00"), BigDecimal.ZERO);
        assertEquals(0, new BigDecimal("240.00").compareTo(m));
    }

    @Test
    void penaliteDeRetard() {
        // 2 jours de retard : 1,5 x 100 x 2 = 300,00
        BigDecimal p = PriceCalculator.penalite(2, new BigDecimal("100"), new BigDecimal("1.5"));
        assertEquals(0, new BigDecimal("300.00").compareTo(p));
    }
}
