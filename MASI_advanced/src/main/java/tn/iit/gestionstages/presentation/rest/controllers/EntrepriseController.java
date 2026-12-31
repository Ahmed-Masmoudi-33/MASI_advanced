package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.EntrepriseRequest;
import tn.iit.gestionstages.application.dto.response.EntrepriseResponse;
import tn.iit.gestionstages.entity.FabriqueEntites;
import tn.iit.gestionstages.service.EntrepriseService;

@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseController {
    private final EntrepriseService service;

    public EntrepriseController(EntrepriseService service) {
        this.service = service;
    }

    @GetMapping
    public List<EntrepriseResponse> lister() {
        return service.obtenirToutes().stream().map(EntrepriseResponse::depuis).toList();
    }

    @GetMapping("/{id}")
    public EntrepriseResponse consulter(@PathVariable("id") Long id) {
        return EntrepriseResponse.depuis(service.obtenirParId(id));
    }

    @PostMapping
    public ResponseEntity<EntrepriseResponse> creer(@Valid @RequestBody EntrepriseRequest request) {
        EntrepriseResponse response = EntrepriseResponse.depuis(
                service.creer(FabriqueEntites.entreprise(request.nom(), request.adresse(), request.telephone(), request.email())));
        return ResponseEntity.created(URI.create("/api/entreprises/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public EntrepriseResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody EntrepriseRequest request) {
        return EntrepriseResponse.depuis(service.modifier(id,
                FabriqueEntites.entreprise(request.nom(), request.adresse(), request.telephone(), request.email())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
