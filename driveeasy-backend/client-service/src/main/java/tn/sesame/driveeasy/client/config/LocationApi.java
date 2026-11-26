package tn.sesame.driveeasy.client.config;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tn.sesame.driveeasy.client.exception.ExternalServiceException;

/** Appel synchrone client-service -> location-service (pour refuser la suppression d'un client ayant une location active). */
@Component
public class LocationApi {

    private final RestClient rest;

    public LocationApi(RestClient.Builder builder) {
        this.rest = builder.clone().baseUrl("http://location-service").build();
    }

    public boolean aLocationActive(Long clientId) {
        try {
            ActiveResponse r = rest.get().uri("/locations/client/{id}/active", clientId)
                    .retrieve().body(ActiveResponse.class);
            return r != null && r.active();
        } catch (RestClientException e) {
            throw new ExternalServiceException("location-service indisponible : suppression impossible", e);
        }
    }

    private record ActiveResponse(boolean active) {}
}
