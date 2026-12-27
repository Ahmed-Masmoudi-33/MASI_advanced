package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.ObservationRequest;
import tn.iit.gestionstages.application.dto.response.ObservationResponse;
import tn.iit.gestionstages.application.service.ObservationApiService;

@RestController
@RequestMapping("/api/observations")
public class ObservationController {
    private final ObservationApiService service;

    public ObservationController(ObservationApiService service) {
        this.service = service;
    }

    @GetMapping
    public List<ObservationResponse> lister(
            @RequestParam(name = "stageId", required = false) Long stageId,
            @RequestParam(name = "etudiantId", required = false) Long etudiantId,
            @RequestParam(name = "enseignantId", required = false) Long enseignantId) {
        return service.lister(stageId, etudiantId, enseignantId);
    }

    @GetMapping("/{id}")
    public ObservationResponse consulter(@PathVariable("id") Long id) {
        return service.consulter(id);
    }

    @PostMapping
    public ResponseEntity<ObservationResponse> creer(@Valid @RequestBody ObservationRequest request) {
        ObservationResponse response = service.creer(request);
        return ResponseEntity.created(URI.create("/api/observations/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public ObservationResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody ObservationRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
