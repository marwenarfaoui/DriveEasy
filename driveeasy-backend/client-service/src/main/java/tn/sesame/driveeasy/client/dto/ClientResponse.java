package tn.sesame.driveeasy.client.dto;

import java.time.LocalDate;
import tn.sesame.driveeasy.client.model.CategorieClient;
import tn.sesame.driveeasy.client.model.Client;

/** Objet renvoyé aux clients de l'API. */
public record ClientResponse(Long id, String cin, String nom, String prenom, LocalDate dateNaissance, String email,
                             String telephone, String adresse, String numeroPermis, LocalDate dateExpirationPermis,
                             CategorieClient categorieClient, LocalDate dateInscription) {

    public static ClientResponse from(Client c) {
        return new ClientResponse(c.getId(), c.getCin(), c.getNom(), c.getPrenom(), c.getDateNaissance(), c.getEmail(),
                c.getTelephone(), c.getAdresse(), c.getNumeroPermis(), c.getDateExpirationPermis(),
                c.getCategorieClient(), c.getDateInscription());
    }
}
