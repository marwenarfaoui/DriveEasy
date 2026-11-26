package tn.sesame.driveeasy.location.remote;

import java.math.BigDecimal;

/** Vue d'un véhicule reçue de vehicule-service (champs inconnus ignorés). */
public record VehiculeDto(Long id, String immatriculation, String marque, String modele, String categorie,
                          String statut, Integer kilometrage, BigDecimal prixJournalier, String imageUrl) {}
