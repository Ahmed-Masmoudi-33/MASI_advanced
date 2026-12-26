package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.LivrableRequest;
import tn.iit.gestionstages.application.dto.response.LivrableResponse;
import tn.iit.gestionstages.application.service.LivrableApiService;

@RestController
@RequestMapping("/api/livrables")
public class LivrableController {
    private final LivrableApiService service;

    public LivrableController(LivrableApiService service) {
        this.service = service;
    }

    @GetMapping
    public List<LivrableResponse> lister(
            @RequestParam(name = "stageId", required = false) Long stageId,
            @RequestParam(name = "etudiantId", required = false) Long etudiantId,
            @RequestParam(name = "enseignantId", required = false) Long enseignantId) {
        return service.lister(stageId, etudiantId, enseignantId);
    }

    @GetMapping("/{id}")
    public LivrableResponse consulter(@PathVariable("id") Long id) {
        return service.consulter(id);
    }

    @PostMapping
    public ResponseEntity<LivrableResponse> creer(@Valid @RequestBody LivrableRequest request) {
        LivrableResponse response = service.creer(request);
        return ResponseEntity.created(URI.create("/api/livrables/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public LivrableResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody LivrableRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
