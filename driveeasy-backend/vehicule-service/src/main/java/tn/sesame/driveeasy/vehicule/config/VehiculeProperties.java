package tn.sesame.driveeasy.vehicule.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Propriétés métier externalisées dans config-repo/vehicule-service.yml. */
@ConfigurationProperties(prefix = "vehicule")
public record VehiculeProperties(int anneeMinimum) {}
