package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.ObservationRequest;
import tn.iit.gestionstages.application.dto.response.ObservationResponse;
import tn.iit.gestionstages.application.service.ObservationApiService;
import tn.iit.gestionstages.entity.RoleCompte;
import tn.iit.gestionstages.security.AccesMetier;
import tn.iit.gestionstages.security.CompteDetails;
import tn.iit.gestionstages.security.SecurityUtils;

@RestController
@RequestMapping("/api/observations")
public class ObservationController {
    private final ObservationApiService service;
    private final AccesMetier acces;

    public ObservationController(ObservationApiService service, AccesMetier acces) {
        this.service = service;
        this.acces = acces;
    }

    @GetMapping
    public List<ObservationResponse> lister(
            @RequestParam(name = "stageId", required = false) Long stageId,
            @RequestParam(name = "etudiantId", required = false) Long etudiantId,
            @RequestParam(name = "enseignantId", required = false) Long enseignantId) {
        CompteDetails compte = SecurityUtils.requireCompte();
        if (compte.getRole() == RoleCompte.ENSEIGNANT) {
            enseignantId = compte.getEnseignantId();
        } else if (compte.getRole() == RoleCompte.ETUDIANT) {
            etudiantId = compte.getEtudiantId();
        }
        return service.lister(stageId, etudiantId, enseignantId);
    }

    @GetMapping("/{id}")
    public ObservationResponse consulter(@PathVariable("id") Long id) {
        ObservationResponse response = service.consulter(id);
        acces.stageAccessible(response.stageId());
        return response;
    }

    @PostMapping
    public ResponseEntity<ObservationResponse> creer(@Valid @RequestBody ObservationRequest request) {
        acces.exigerEnseignantDuStage(request.stageId());
        ObservationResponse response = service.creer(request);
        return ResponseEntity.created(URI.create("/api/observations/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public ObservationResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody ObservationRequest request) {
        acces.exigerEnseignantDuStage(request.stageId());
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        ObservationResponse existant = service.consulter(id);
        acces.exigerEnseignantDuStage(existant.stageId());
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
