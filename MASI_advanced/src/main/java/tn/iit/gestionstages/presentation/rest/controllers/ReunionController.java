package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.ReunionRequest;
import tn.iit.gestionstages.application.dto.request.ReponseReunionRequest;
import tn.iit.gestionstages.application.dto.response.ReunionResponse;
import tn.iit.gestionstages.application.service.ReunionApiService;
import tn.iit.gestionstages.entity.RoleCompte;
import tn.iit.gestionstages.security.AccesMetier;
import tn.iit.gestionstages.security.CompteDetails;
import tn.iit.gestionstages.security.SecurityUtils;

@RestController
@RequestMapping("/api/reunions")
public class ReunionController {
    private final ReunionApiService service;
    private final AccesMetier acces;

    public ReunionController(ReunionApiService service, AccesMetier acces) {
        this.service = service;
        this.acces = acces;
    }

    @GetMapping
    public List<ReunionResponse> lister(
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
    public ReunionResponse consulter(@PathVariable("id") Long id) {
        ReunionResponse response = service.consulter(id);
        acces.stageAccessible(response.stageId());
        return response;
    }

    @PostMapping
    public ResponseEntity<ReunionResponse> creer(@Valid @RequestBody ReunionRequest request) {
        acces.exigerEnseignantDuStage(request.stageId());
        ReunionResponse response = service.creer(request);
        return ResponseEntity.created(URI.create("/api/reunions/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public ReunionResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody ReunionRequest request) {
        acces.exigerEnseignantDuStage(service.consulter(id).stageId());
        acces.exigerEnseignantDuStage(request.stageId());
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/reponse")
    public ReunionResponse repondre(@PathVariable("id") Long id,
                                    @Valid @RequestBody ReponseReunionRequest request) {
        // L'identité de l'étudiant provient exclusivement de la session authentifiée.
        return service.repondre(id, SecurityUtils.requireEtudiantId(), request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        ReunionResponse existant = service.consulter(id);
        acces.exigerEnseignantDuStage(existant.stageId());
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
