package tn.sesame.driveeasy.location.repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;
import tn.sesame.driveeasy.location.model.Location;
import tn.sesame.driveeasy.location.model.StatutLocation;

/** Stockage EN RAM (aucune base de données). */
@Repository
public class LocationRepository {

    private final Map<Long, Location> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<Location> findAll() {
        return store.values().stream().sorted(Comparator.comparing(Location::getId)).toList();
    }

    public Optional<Location> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Location save(Location l) {
        if (l.getId() == null) {
            l.setId(sequence.incrementAndGet());
        }
        store.put(l.getId(), l);
        return l;
    }

    /** Vrai si le véhicule a déjà une location RESERVEE / EN_COURS qui chevauche [debut, fin[. */
    public boolean existsOverlap(Long vehiculeId, LocalDate debut, LocalDate fin) {
        return store.values().stream()
                .filter(l -> l.getVehiculeId().equals(vehiculeId))
                .filter(l -> l.getStatut() == StatutLocation.RESERVEE || l.getStatut() == StatutLocation.EN_COURS)
                .anyMatch(l -> l.getDateDebut().isBefore(fin) && l.getDateFinPrevue().isAfter(debut));
    }
}
