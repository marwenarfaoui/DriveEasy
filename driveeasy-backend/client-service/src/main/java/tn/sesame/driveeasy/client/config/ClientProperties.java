package tn.sesame.driveeasy.client.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Propriétés métier externalisées dans config-repo/client-service.yml. */
@ConfigurationProperties(prefix = "client")
public record ClientProperties(int ageMinimum) {}
