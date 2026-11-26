package tn.sesame.driveeasy.client.dto;

/** Résultat du contrôle d'éligibilité : âge >= 21 ans et permis non expiré. */
public record EligibiliteResponse(boolean eligible, int age, boolean permisValide, String raison) {}
