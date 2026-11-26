package tn.sesame.driveeasy.vehicule.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Entité interne (stockée en RAM). Jamais exposée directement : on passe par les DTO. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vehicule {
    private Long id;
    private String immatriculation;
    private String marque;
    private String modele;
    private Integer annee;
    private String couleur;
    private Carburant carburant;
    private Boite boite;
    private CategorieVehicule categorie;
    private Integer nbPlaces;
    private Integer kilometrage;
    private BigDecimal prixJournalier;
    private StatutVehicule statut;
    private String imageUrl;
}
