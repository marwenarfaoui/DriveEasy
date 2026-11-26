package tn.sesame.driveeasy.vehicule.exception;

/** Un autre microservice est injoignable ou a échoué. */
public class ExternalServiceException extends RuntimeException {
    public ExternalServiceException(String message, Throwable cause) { super(message, cause); }
}
