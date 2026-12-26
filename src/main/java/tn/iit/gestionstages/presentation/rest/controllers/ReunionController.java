package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.ReunionRequest;
import tn.iit.gestionstages.application.dto.response.ReunionResponse;
import tn.iit.gestionstages.application.service.ReunionApiService;

@RestController
@RequestMapping("/api/reunions")
public class ReunionController {
    private final ReunionApiService service;

    public ReunionController(ReunionApiService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReunionResponse> lister(
            @RequestParam(name = "stageId", required = false) Long stageId,
            @RequestParam(name = "etudiantId", required = false) Long etudiantId,
            @RequestParam(name = "enseignantId", required = false) Long enseignantId) {
        return service.lister(stageId, etudiantId, enseignantId);
    }

    @GetMapping("/{id}")
    public ReunionResponse consulter(@PathVariable("id") Long id) {
        return service.consulter(id);
    }

    @PostMapping
    public ResponseEntity<ReunionResponse> creer(@Valid @RequestBody ReunionRequest request) {
        ReunionResponse response = service.creer(request);
        return ResponseEntity.created(URI.create("/api/reunions/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public ReunionResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody ReunionRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
