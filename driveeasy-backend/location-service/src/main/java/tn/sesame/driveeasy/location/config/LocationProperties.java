package tn.sesame.driveeasy.location.config;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Règles de gestion externalisées dans config-repo/location-service.yml. */
@ConfigurationProperties(prefix = "location")
public record LocationProperties(BigDecimal penaliteMultiplicateur, BigDecimal remiseFidele, BigDecimal remiseVip,
                                 int seuilFidele, int seuilVip) {
    /** Remise de fidélité selon la catégorie du client (FIDELE 5 %, VIP 10 %). */
    public BigDecimal remise(String categorieClient) {
        return switch (categorieClient == null ? "" : categorieClient) {
            case "VIP" -> remiseVip;
            case "FIDELE" -> remiseFidele;
            default -> BigDecimal.ZERO;
        };
    }
}
