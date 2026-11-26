package tn.sesame.driveeasy.client.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;
import org.springframework.stereotype.Repository;
import tn.sesame.driveeasy.client.model.Client;

/** Stockage EN RAM (aucune base de données). */
@Repository
public class ClientRepository {

    private final Map<Long, Client> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<Client> findAll() {
        return store.values().stream().sorted(Comparator.comparing(Client::getId)).toList();
    }

    public Optional<Client> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    /** Vrai si un AUTRE client (id différent de excludeId) vérifie le prédicat (sert aux contrôles d'unicité). */
    public boolean existsOther(Predicate<Client> condition, Long excludeId) {
        return store.values().stream().filter(c -> !c.getId().equals(excludeId)).anyMatch(condition);
    }

    public Client save(Client c) {
        if (c.getId() == null) {
            c.setId(sequence.incrementAndGet());
        }
        store.put(c.getId(), c);
        return c;
    }

    public void deleteById(Long id) {
        store.remove(id);
    }
}
