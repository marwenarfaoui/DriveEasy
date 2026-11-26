package tn.sesame.driveeasy.vehicule.controller;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.sesame.driveeasy.vehicule.dto.StatutRequest;
import tn.sesame.driveeasy.vehicule.dto.VehiculeRequest;
import tn.sesame.driveeasy.vehicule.dto.VehiculeResponse;
import tn.sesame.driveeasy.vehicule.model.Carburant;
import tn.sesame.driveeasy.vehicule.model.CategorieVehicule;
import tn.sesame.driveeasy.vehicule.model.StatutVehicule;
import tn.sesame.driveeasy.vehicule.service.VehiculeService;

@RestController
@RequestMapping("/vehicules")
public class VehiculeController {

    private final VehiculeService service;

    public VehiculeController(VehiculeService service) {
        this.service = service;
    }

    @GetMapping
    public List<VehiculeResponse> lister(
            @RequestParam(name = "categorie", required = false) CategorieVehicule categorie,
            @RequestParam(name = "carburant", required = false) Carburant carburant,
            @RequestParam(name = "statut", required = false) StatutVehicule statut,
            @RequestParam(name = "prixMax", required = false) BigDecimal prixMax) {
        return service.lister(categorie, carburant, statut, prixMax).stream().map(VehiculeResponse::from).toList();
    }

    @GetMapping("/disponibles")
    public List<VehiculeResponse> disponibles(
            @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return service.disponibles(dateDebut, dateFin).stream().map(VehiculeResponse::from).toList();
    }

    @GetMapping("/{id}")
    public VehiculeResponse detail(@PathVariable("id") Long id) {
        return VehiculeResponse.from(service.trouver(id));
    }

    @PostMapping
    public ResponseEntity<VehiculeResponse> creer(@Valid @RequestBody VehiculeRequest request) {
        VehiculeResponse cree = VehiculeResponse.from(service.creer(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(cree.id()).toUri();
        return ResponseEntity.created(location).body(cree);   // 201
    }

    @PutMapping("/{id}")
    public VehiculeResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody VehiculeRequest request) {
        return VehiculeResponse.from(service.modifier(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)   // 204
    public void supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
    }

    @PatchMapping("/{id}/statut")
    public VehiculeResponse changerStatut(@PathVariable("id") Long id, @Valid @RequestBody StatutRequest request) {
        return VehiculeResponse.from(service.changerStatut(id, request));
    }
}
