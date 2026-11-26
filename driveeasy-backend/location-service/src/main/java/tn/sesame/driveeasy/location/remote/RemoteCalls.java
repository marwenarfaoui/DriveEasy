package tn.sesame.driveeasy.location.remote;

import java.util.function.Supplier;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import tn.sesame.driveeasy.location.exception.BadRequestException;
import tn.sesame.driveeasy.location.exception.ConflictException;
import tn.sesame.driveeasy.location.exception.ExternalServiceException;
import tn.sesame.driveeasy.location.exception.NotFoundException;

/** Traduit les erreurs HTTP d'un autre microservice en exceptions métier locales (gestion des erreurs distribuées). */
final class RemoteCalls {

    private RemoteCalls() {}

    static <T> T call(String service, Supplier<T> appel) {
        try {
            return appel.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException(service + " : ressource introuvable");
        } catch (HttpClientErrorException.Conflict e) {
            throw new ConflictException(service + " a refusé l'opération : " + e.getResponseBodyAsString());
        } catch (HttpClientErrorException e) {
            throw new BadRequestException(service + " a rejeté la requête (" + e.getStatusCode().value() + ")");
        } catch (RestClientException e) {
            // service arrêté, timeout, erreur 5xx...
            throw new ExternalServiceException(service + " indisponible", e);
        }
    }
}
