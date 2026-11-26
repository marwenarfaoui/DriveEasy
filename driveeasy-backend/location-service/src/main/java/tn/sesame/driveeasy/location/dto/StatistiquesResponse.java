package tn.sesame.driveeasy.location.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Indicateurs : chiffre d'affaires, taux d'occupation (%), véhicules les plus loués. */
public record StatistiquesResponse(BigDecimal chiffreAffaires, BigDecimal chiffreAffairesMois, double tauxOccupation,
                                   Map<String, Long> locationsParStatut, List<TopVehicule> topVehicules) {

    public record TopVehicule(Long vehiculeId, String libelle, long nbLocations) {}
}
