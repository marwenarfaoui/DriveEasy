package tn.sesame.driveeasy.location.remote;

/** Vue d'un client reçue de client-service (champs inconnus ignorés). */
public record ClientDto(Long id, String nom, String prenom, String email, String categorieClient) {}
