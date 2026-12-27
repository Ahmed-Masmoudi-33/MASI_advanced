package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.AffectationEnseignantRequest;
import tn.iit.gestionstages.application.dto.request.StageRequest;
import tn.iit.gestionstages.application.dto.response.StageResponse;
import tn.iit.gestionstages.application.service.StageApiService;
import tn.iit.gestionstages.entity.StatutStage;

@RestController
@RequestMapping("/api/stages")
public class StageController {
    private final StageApiService service;

    public StageController(StageApiService service) {
        this.service = service;
    }

    @GetMapping
    public List<StageResponse> lister(
            @RequestParam(name = "etudiantId", required = false) Long etudiantId,
            @RequestParam(name = "enseignantId", required = false) Long enseignantId,
            @RequestParam(name = "entrepriseId", required = false) Long entrepriseId,
            @RequestParam(name = "statut", required = false) StatutStage statut) {
        return service.lister(etudiantId, enseignantId, entrepriseId, statut);
    }

    @GetMapping("/{id}")
    public StageResponse consulter(@PathVariable("id") Long id) {
        return service.consulter(id);
    }

    @PostMapping
    public ResponseEntity<StageResponse> creer(@Valid @RequestBody StageRequest request) {
        StageResponse response = service.creer(request);
        return ResponseEntity.created(URI.create("/api/stages/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public StageResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody StageRequest request) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/enseignant")
    public StageResponse affecterEnseignant(@PathVariable("id") Long id,
                                           @Valid @RequestBody AffectationEnseignantRequest request) {
        return service.affecterEnseignant(id, request.enseignantId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
