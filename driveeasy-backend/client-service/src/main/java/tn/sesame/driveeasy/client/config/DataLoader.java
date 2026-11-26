package tn.sesame.driveeasy.client.config;

import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.sesame.driveeasy.client.model.CategorieClient;
import tn.sesame.driveeasy.client.model.Client;
import tn.sesame.driveeasy.client.repository.ClientRepository;

/** Jeu de données de démonstration chargé en RAM au démarrage. */
@Component
public class DataLoader implements CommandLineRunner {

    private final ClientRepository repository;

    public DataLoader(ClientRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        LocalDate now = LocalDate.now();
        add("12345678", "Ben Ali", "Mohamed", now.minusYears(30), "mohamed.benali@mail.tn", "P-1001", now.plusYears(3), CategorieClient.STANDARD);
        add("23456789", "Trabelsi", "Sarra", now.minusYears(35), "sarra.trabelsi@mail.tn", "P-1002", now.plusYears(2), CategorieClient.FIDELE);
        add("34567890", "Gharbi", "Youssef", now.minusYears(45), "youssef.gharbi@mail.tn", "P-1003", now.plusYears(5), CategorieClient.VIP);
        add("45678901", "Mejri", "Amine", now.minusYears(19), "amine.mejri@mail.tn", "P-1004", now.plusYears(4), CategorieClient.STANDARD);     // trop jeune
        add("56789012", "Haddad", "Ines", now.minusYears(28), "ines.haddad@mail.tn", "P-1005", now.minusMonths(2), CategorieClient.STANDARD);   // permis expiré
    }

    private void add(String cin, String nom, String prenom, LocalDate naissance, String email, String permis,
                     LocalDate expiration, CategorieClient categorie) {
        repository.save(Client.builder().cin(cin).nom(nom).prenom(prenom).dateNaissance(naissance).email(email)
                .telephone("+216 20 000 000").adresse("Tunis").numeroPermis(permis).dateExpirationPermis(expiration)
                .categorieClient(categorie).dateInscription(LocalDate.now()).build());
    }
}
