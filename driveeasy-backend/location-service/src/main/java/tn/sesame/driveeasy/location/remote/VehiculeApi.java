package tn.sesame.driveeasy.location.remote;

import java.time.LocalDate;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Appels synchrones location-service -> vehicule-service (nom résolu par Eureka). */
@Component
public class VehiculeApi {

    private static final String SERVICE = "vehicule-service";
    private final RestClient rest;

    public VehiculeApi(RestClient.Builder builder) {
        this.rest = builder.clone().baseUrl("http://vehicule-service").build();
    }

    public VehiculeDto get(Long id) {
        return RemoteCalls.call(SERVICE, () -> rest.get().uri("/vehicules/{id}", id).retrieve().body(VehiculeDto.class));
    }

    public List<VehiculeDto> lister() {
        return RemoteCalls.call(SERVICE, () -> rest.get().uri("/vehicules").retrieve()
                .body(new ParameterizedTypeReference<List<VehiculeDto>>() {}));
    }

    public List<VehiculeDto> disponibles(LocalDate debut, LocalDate fin) {
        return RemoteCalls.call(SERVICE, () -> rest.get()
                .uri("/vehicules/disponibles?dateDebut={d}&dateFin={f}", debut, fin).retrieve()
                .body(new ParameterizedTypeReference<List<VehiculeDto>>() {}));
    }

    /** PATCH /vehicules/{id}/statut (kilometrage peut être null). */
    public void changerStatut(Long id, String statut, Integer kilometrage) {
        RemoteCalls.call(SERVICE, () -> rest.patch().uri("/vehicules/{id}/statut", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new StatutBody(statut, kilometrage))
                .retrieve().toBodilessEntity());
    }

    private record StatutBody(String statut, Integer kilometrage) {}
}
