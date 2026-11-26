package tn.sesame.driveeasy.client.service;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import tn.sesame.driveeasy.client.config.ClientProperties;
import tn.sesame.driveeasy.client.config.LocationApi;
import tn.sesame.driveeasy.client.dto.ClientRequest;
import tn.sesame.driveeasy.client.dto.EligibiliteResponse;
import tn.sesame.driveeasy.client.exception.ConflictException;
import tn.sesame.driveeasy.client.exception.NotFoundException;
import tn.sesame.driveeasy.client.model.CategorieClient;
import tn.sesame.driveeasy.client.model.Client;
import tn.sesame.driveeasy.client.repository.ClientRepository;

@Service
public class ClientService {

    private final ClientRepository repository;
    private final ClientProperties props;
    private final LocationApi locationApi;

    public ClientService(ClientRepository repository, ClientProperties props, LocationApi locationApi) {
        this.repository = repository;
        this.props = props;
        this.locationApi = locationApi;
    }

    /** Recherche (insensible à la casse) par nom, prénom, CIN ou email. */
    public List<Client> rechercher(String recherche) {
        if (recherche == null || recherche.isBlank()) {
            return repository.findAll();
        }
        String q = recherche.trim().toLowerCase(Locale.ROOT);
        return repository.findAll().stream()
                .filter(c -> c.getNom().toLowerCase(Locale.ROOT).contains(q)
                        || c.getPrenom().toLowerCase(Locale.ROOT).contains(q)
                        || c.getCin().contains(q)
                        || c.getEmail().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    public Client trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Client introuvable : id=" + id));
    }

    public synchronized Client creer(ClientRequest r) {
        verifierUnicite(r, null);
        Client c = new Client();
        appliquer(c, r);
        c.setCategorieClient(CategorieClient.STANDARD);
        c.setDateInscription(LocalDate.now());
        return repository.save(c);
    }

    public synchronized Client modifier(Long id, ClientRequest r) {
        Client c = trouver(id);
        verifierUnicite(r, id);
        appliquer(c, r);
        return repository.save(c);
    }

    /** Suppression refusée (409) si le client a une location active : on interroge location-service. */
    public synchronized void supprimer(Long id) {
        trouver(id);
        if (locationApi.aLocationActive(id)) {
            throw new ConflictException("Suppression impossible : le client a une location active");
        }
        repository.deleteById(id);
    }

    public synchronized Client changerCategorie(Long id, CategorieClient categorie) {
        Client c = trouver(id);
        c.setCategorieClient(categorie);
        return repository.save(c);
    }

    /**
     * Éligibilité : au moins 21 ans (propriété client.age-minimum) et permis non expiré.
     * Si dateFin est fournie, le permis doit rester valide jusqu'à la fin de la location.
     */
    public EligibiliteResponse eligibilite(Long id, LocalDate dateFin) {
        Client c = trouver(id);
        LocalDate aujourdhui = LocalDate.now();
        int age = Period.between(c.getDateNaissance(), aujourdhui).getYears();
        LocalDate limite = (dateFin != null && dateFin.isAfter(aujourdhui)) ? dateFin : aujourdhui;
        boolean ageOk = age >= props.ageMinimum();
        boolean permisValide = !c.getDateExpirationPermis().isBefore(limite);

        List<String> raisons = new ArrayList<>();
        if (!ageOk) raisons.add("âge insuffisant (" + age + " ans, minimum " + props.ageMinimum() + ")");
        if (!permisValide) raisons.add("permis expiré ou expirant avant la fin de la location");
        boolean eligible = ageOk && permisValide;
        return new EligibiliteResponse(eligible, age, permisValide, eligible ? "Client éligible" : String.join(" ; ", raisons));
    }

    private void verifierUnicite(ClientRequest r, Long excludeId) {
        if (repository.existsOther(c -> c.getCin().equals(r.cin()), excludeId))
            throw new ConflictException("CIN déjà utilisé : " + r.cin());
        if (repository.existsOther(c -> c.getEmail().equalsIgnoreCase(r.email()), excludeId))
            throw new ConflictException("Email déjà utilisé : " + r.email());
        if (repository.existsOther(c -> c.getNumeroPermis().equalsIgnoreCase(r.numeroPermis()), excludeId))
            throw new ConflictException("Numéro de permis déjà utilisé : " + r.numeroPermis());
    }

    private void appliquer(Client c, ClientRequest r) {
        c.setCin(r.cin());
        c.setNom(r.nom());
        c.setPrenom(r.prenom());
        c.setDateNaissance(r.dateNaissance());
        c.setEmail(r.email());
        c.setTelephone(r.telephone());
        c.setAdresse(r.adresse());
        c.setNumeroPermis(r.numeroPermis());
        c.setDateExpirationPermis(r.dateExpirationPermis());
    }
}
