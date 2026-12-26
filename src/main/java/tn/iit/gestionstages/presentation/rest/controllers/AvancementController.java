package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.AvancementRequest;
import tn.iit.gestionstages.application.dto.response.AvancementResponse;
import tn.iit.gestionstages.application.service.AvancementApiService;
import tn.iit.gestionstages.entity.StatutAvancement;

@RestController
@RequestMapping("/api/avancements")
public class AvancementController {
    private final AvancementApiService service;

    public AvancementController(AvancementApiService service) {
        this.service = service;
    }

    @GetMapping
    public List<AvancementResponse> lister(
            @RequestParam(name = "stageId", required = false) Long stageId,
            @RequestParam(name = "etudiantId", required = false) Long etudiantId,
            @RequestParam(name = "enseignantId", required = false) Long enseignantId,
            @RequestParam(name = "statut", required = false) StatutAvancement statut) {
        return service.lister(stageId, etudiantId, enseignantId, statut);
    }

    @GetMapping("/{id}")
    public AvancementResponse consulter(@PathVariable("id") Long id) {
        return service.consulter(id);
    }

    @PostMapping
    public ResponseEntity<AvancementResponse> creer(@Valid @RequestBody AvancementRequest request) {
        AvancementResponse response = service.creer(request);
        return ResponseEntity.created(URI.create("/api/avancements/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public AvancementResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody AvancementRequest request) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/validation")
    public AvancementResponse valider(@PathVariable("id") Long id) {
        return service.valider(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
