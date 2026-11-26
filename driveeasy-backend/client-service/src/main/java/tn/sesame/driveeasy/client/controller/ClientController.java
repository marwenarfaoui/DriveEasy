package tn.sesame.driveeasy.client.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.sesame.driveeasy.client.dto.CategorieRequest;
import tn.sesame.driveeasy.client.dto.ClientRequest;
import tn.sesame.driveeasy.client.dto.ClientResponse;
import tn.sesame.driveeasy.client.dto.EligibiliteResponse;
import tn.sesame.driveeasy.client.service.ClientService;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClientResponse> rechercher(@RequestParam(name = "recherche", required = false) String recherche) {
        return service.rechercher(recherche).stream().map(ClientResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ClientResponse detail(@PathVariable("id") Long id) {
        return ClientResponse.from(service.trouver(id));
    }

    @PostMapping
    public ResponseEntity<ClientResponse> creer(@Valid @RequestBody ClientRequest request) {
        ClientResponse cree = ClientResponse.from(service.creer(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(cree.id()).toUri();
        return ResponseEntity.created(location).body(cree);   // 201
    }

    @PutMapping("/{id}")
    public ClientResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody ClientRequest request) {
        return ClientResponse.from(service.modifier(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)   // 204
    public void supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
    }

    @GetMapping("/{id}/eligibilite")
    public EligibiliteResponse eligibilite(@PathVariable("id") Long id,
            @RequestParam(name = "dateFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return service.eligibilite(id, dateFin);
    }

    @PatchMapping("/{id}/categorie")
    public ClientResponse changerCategorie(@PathVariable("id") Long id, @Valid @RequestBody CategorieRequest request) {
        return ClientResponse.from(service.changerCategorie(id, request.categorieClient()));
    }
}
