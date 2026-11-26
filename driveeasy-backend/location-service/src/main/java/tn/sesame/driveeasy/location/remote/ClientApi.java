package tn.sesame.driveeasy.location.remote;

import java.time.LocalDate;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Appels synchrones location-service -> client-service (nom résolu par Eureka). */
@Component
public class ClientApi {

    private static final String SERVICE = "client-service";
    private final RestClient rest;

    public ClientApi(RestClient.Builder builder) {
        this.rest = builder.clone().baseUrl("http://client-service").build();
    }

    public ClientDto get(Long id) {
        return RemoteCalls.call(SERVICE, () -> rest.get().uri("/clients/{id}", id).retrieve().body(ClientDto.class));
    }

    /** GET /clients/{id}/eligibilite : le permis doit rester valide jusqu'à dateFin. */
    public EligibiliteDto eligibilite(Long id, LocalDate dateFin) {
        return RemoteCalls.call(SERVICE, () -> rest.get()
                .uri("/clients/{id}/eligibilite?dateFin={d}", id, dateFin).retrieve().body(EligibiliteDto.class));
    }

    /** PATCH /clients/{id}/categorie (passage FIDELE / VIP). */
    public void changerCategorie(Long id, String categorie) {
        RemoteCalls.call(SERVICE, () -> rest.patch().uri("/clients/{id}/categorie", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("categorieClient", categorie))
                .retrieve().toBodilessEntity());
    }
}
