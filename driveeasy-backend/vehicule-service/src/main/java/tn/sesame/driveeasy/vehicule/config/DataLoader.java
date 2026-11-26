package tn.sesame.driveeasy.vehicule.config;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.sesame.driveeasy.vehicule.model.Boite;
import tn.sesame.driveeasy.vehicule.model.CategorieVehicule;
import tn.sesame.driveeasy.vehicule.model.Carburant;
import tn.sesame.driveeasy.vehicule.model.StatutVehicule;
import tn.sesame.driveeasy.vehicule.model.Vehicule;
import tn.sesame.driveeasy.vehicule.repository.VehiculeRepository;

/** Jeu de données de démonstration chargé en RAM au démarrage. */
@Component
public class DataLoader implements CommandLineRunner {

    private final VehiculeRepository repository;

    public DataLoader(VehiculeRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        add("123 TUN 4567", "Renault", "Clio", 2022, "Blanc", Carburant.ESSENCE, Boite.MANUELLE, CategorieVehicule.ECONOMIQUE, 5, 28000, "85", StatutVehicule.DISPONIBLE);
        add("234 TUN 5678", "Peugeot", "208", 2023, "Rouge", Carburant.ESSENCE, Boite.MANUELLE, CategorieVehicule.ECONOMIQUE, 5, 15000, "90", StatutVehicule.DISPONIBLE);
        add("345 TUN 6789", "Volkswagen", "Golf", 2021, "Gris", Carburant.DIESEL, Boite.AUTOMATIQUE, CategorieVehicule.BERLINE, 5, 52000, "120", StatutVehicule.DISPONIBLE);
        add("456 TUN 7890", "Toyota", "Yaris Hybrid", 2023, "Bleu", Carburant.HYBRIDE, Boite.AUTOMATIQUE, CategorieVehicule.ECONOMIQUE, 5, 12000, "110", StatutVehicule.DISPONIBLE);
        add("567 TUN 8901", "Hyundai", "Tucson", 2022, "Noir", Carburant.DIESEL, Boite.AUTOMATIQUE, CategorieVehicule.SUV, 5, 41000, "150", StatutVehicule.DISPONIBLE);
        add("678 TUN 9012", "Kia", "Sportage", 2024, "Blanc", Carburant.HYBRIDE, Boite.AUTOMATIQUE, CategorieVehicule.SUV, 5, 6000, "170", StatutVehicule.DISPONIBLE);
        add("789 TUN 0123", "Mercedes", "Classe C", 2023, "Noir", Carburant.DIESEL, Boite.AUTOMATIQUE, CategorieVehicule.LUXE, 5, 18000, "260", StatutVehicule.DISPONIBLE);
        add("890 TUN 1234", "Dacia", "Sandero", 2020, "Orange", Carburant.ESSENCE, Boite.MANUELLE, CategorieVehicule.ECONOMIQUE, 5, 87000, "70", StatutVehicule.MAINTENANCE);
    }

    private void add(String immat, String marque, String modele, int annee, String couleur, Carburant carburant,
                     Boite boite, CategorieVehicule categorie, int places, int km, String prix, StatutVehicule statut) {
        repository.save(Vehicule.builder()
                .immatriculation(immat).marque(marque).modele(modele).annee(annee).couleur(couleur)
                .carburant(carburant).boite(boite).categorie(categorie).nbPlaces(places).kilometrage(km)
                .prixJournalier(new BigDecimal(prix)).statut(statut)
                .imageUrl("https://placehold.co/400x240?text=" + marque + "+" + modele.replace(' ', '+'))
                .build());
    }
}
