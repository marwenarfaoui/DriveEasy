package tn.sesame.driveeasy.location.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import tn.sesame.driveeasy.location.model.Location;
import tn.sesame.driveeasy.location.model.StatutLocation;

public record LocationResponse(Long id, Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFinPrevue,
                               LocalDate dateRetourEffectif, Integer kmDepart, Integer kmRetour,
                               BigDecimal prixJournalierApplique, BigDecimal remiseFidelite, BigDecimal montantTotal,
                               BigDecimal penalite, StatutLocation statut, LocalDate dateCreation) {

    public static LocationResponse from(Location l) {
        return new LocationResponse(l.getId(), l.getClientId(), l.getVehiculeId(), l.getDateDebut(), l.getDateFinPrevue(),
                l.getDateRetourEffectif(), l.getKmDepart(), l.getKmRetour(), l.getPrixJournalierApplique(),
                l.getRemiseFidelite(), l.getMontantTotal(), l.getPenalite(), l.getStatut(), l.getDateCreation());
    }
}
