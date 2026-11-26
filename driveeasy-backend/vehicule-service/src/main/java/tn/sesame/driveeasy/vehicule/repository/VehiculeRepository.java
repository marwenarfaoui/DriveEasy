package tn.sesame.driveeasy.vehicule.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;
import tn.sesame.driveeasy.vehicule.model.Vehicule;

/** Stockage EN RAM (aucune base de données) : une Map thread-safe + un compteur d'identifiants. */
@Repository
public class VehiculeRepository {

    private final Map<Long, Vehicule> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<Vehicule> findAll() {
        return store.values().stream().sorted(Comparator.comparing(Vehicule::getId)).toList();
    }

    public Optional<Vehicule> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    /** Vrai si l'immatriculation existe déjà pour un AUTRE véhicule que excludeId. */
    public boolean existsByImmatriculation(String immatriculation, Long excludeId) {
        return store.values().stream()
                .filter(v -> !v.getId().equals(excludeId))
                .anyMatch(v -> v.getImmatriculation().equalsIgnoreCase(immatriculation.trim()));
    }

    public Vehicule save(Vehicule v) {
        if (v.getId() == null) {
            v.setId(sequence.incrementAndGet());
        }
        store.put(v.getId(), v);
        return v;
    }

    public void deleteById(Long id) {
        store.remove(id);
    }
}
