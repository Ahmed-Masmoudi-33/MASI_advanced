package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.LivrableRequest;
import tn.iit.gestionstages.application.dto.response.LivrableResponse;
import tn.iit.gestionstages.application.service.LivrableApiService;
import tn.iit.gestionstages.entity.RoleCompte;
import tn.iit.gestionstages.security.AccesMetier;
import tn.iit.gestionstages.security.CompteDetails;
import tn.iit.gestionstages.security.SecurityUtils;

@RestController
@RequestMapping("/api/livrables")
public class LivrableController {
    private final LivrableApiService service;
    private final AccesMetier acces;

    public LivrableController(LivrableApiService service, AccesMetier acces) {
        this.service = service;
        this.acces = acces;
    }

    @GetMapping
    public List<LivrableResponse> lister(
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
    public LivrableResponse consulter(@PathVariable("id") Long id) {
        LivrableResponse response = service.consulter(id);
        acces.stageAccessible(response.stageId());
        return response;
    }

    @PostMapping
    public ResponseEntity<LivrableResponse> creer(@Valid @RequestBody LivrableRequest request) {
        acces.exigerEtudiantDuStage(request.stageId());
        LivrableResponse response = service.creer(request);
        return ResponseEntity.created(URI.create("/api/livrables/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public LivrableResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody LivrableRequest request) {
        LivrableResponse existant = service.consulter(id);
        acces.exigerEtudiantDuStage(existant.stageId());
        acces.exigerEtudiantDuStage(request.stageId());
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/validation")
    public LivrableResponse valider(@PathVariable("id") Long id) {
        LivrableResponse existant = service.consulter(id);
        acces.exigerEnseignantDuStage(existant.stageId());
        return service.valider(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        LivrableResponse existant = service.consulter(id);
        acces.exigerEtudiantDuStage(existant.stageId());
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
