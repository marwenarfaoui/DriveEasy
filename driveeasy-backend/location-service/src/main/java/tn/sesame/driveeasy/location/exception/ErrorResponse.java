package tn.sesame.driveeasy.location.exception;

import java.time.Instant;
import java.util.Map;

/** Corps JSON renvoyé en cas d'erreur. */
public record ErrorResponse(Instant timestamp, int status, String error, String message, Map<String, String> details) {}
