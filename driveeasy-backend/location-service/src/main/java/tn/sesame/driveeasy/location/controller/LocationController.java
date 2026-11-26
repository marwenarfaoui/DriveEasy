package tn.sesame.driveeasy.location.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.sesame.driveeasy.location.dto.*;
import tn.sesame.driveeasy.location.model.StatutLocation;
import tn.sesame.driveeasy.location.remote.VehiculeDto;
import tn.sesame.driveeasy.location.service.LocationService;

@RestController
@RequestMapping("/locations")
public class LocationController {

    private final LocationService service;

    public LocationController(LocationService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<LocationResponse> lister(
            @RequestParam(name = "statut", required = false) StatutLocation statut,
            @RequestParam(name = "clientId", required = false) Long clientId,
            @RequestParam(name = "vehiculeId", required = false) Long vehiculeId,
            @RequestParam(name = "dateDebut", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(name = "dateFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return service.lister(statut, clientId, vehiculeId, dateDebut, dateFin, page, size);
    }

    @GetMapping("/statistiques")
    public StatistiquesResponse statistiques() {
        return service.statistiques();
    }

    /** Véhicules libres sur la période (utile à l'assistant "nouvelle location"). */
    @GetMapping("/disponibilite")
    public List<VehiculeDto> disponibilite(
            @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return service.vehiculesDisponibles(dateDebut, dateFin);
    }

    /** Appelé par client-service avant de supprimer un client. */
    @GetMapping("/client/{clientId}/active")
    public Map<String, Boolean> locationActive(@PathVariable("clientId") Long clientId) {
        return Map.of("active", service.clientALocationActive(clientId));
    }

    @GetMapping("/{id}")
    public LocationDetailResponse detail(@PathVariable("id") Long id) {
        return service.detail(id);
    }

    @PostMapping
    public ResponseEntity<LocationResponse> creer(@Valid @RequestBody LocationRequest request) {
        LocationResponse cree = service.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(cree.id()).toUri();
        return ResponseEntity.created(location).body(cree);   // 201
    }

    @PostMapping("/simulation")
    public SimulationResponse simuler(@Valid @RequestBody LocationRequest request) {
        return service.simuler(request);
    }

    @PatchMapping("/{id}/depart")
    public LocationResponse depart(@PathVariable("id") Long id) {
        return service.demarrer(id);
    }

    @PatchMapping("/{id}/retour")
    public LocationResponse retour(@PathVariable("id") Long id, @Valid @RequestBody RetourRequest request) {
        return service.retourner(id, request);
    }

    @PatchMapping("/{id}/annulation")
    public LocationResponse annulation(@PathVariable("id") Long id) {
        return service.annuler(id);
    }
}
