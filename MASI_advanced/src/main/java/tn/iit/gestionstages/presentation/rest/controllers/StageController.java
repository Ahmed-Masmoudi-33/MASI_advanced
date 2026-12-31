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
import tn.iit.gestionstages.entity.RoleCompte;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.security.AccesMetier;
import tn.iit.gestionstages.security.CompteDetails;
import tn.iit.gestionstages.security.SecurityUtils;

@RestController
@RequestMapping("/api/stages")
public class StageController {
    private final StageApiService service;
    private final AccesMetier acces;

    public StageController(StageApiService service, AccesMetier acces) {
        this.service = service;
        this.acces = acces;
    }

    @GetMapping
    public List<StageResponse> lister(
            @RequestParam(name = "etudiantId", required = false) Long etudiantId,
            @RequestParam(name = "enseignantId", required = false) Long enseignantId,
            @RequestParam(name = "entrepriseId", required = false) Long entrepriseId,
            @RequestParam(name = "statut", required = false) StatutStage statut) {
        CompteDetails compte = SecurityUtils.requireCompte();
        if (compte.getRole() == RoleCompte.ENSEIGNANT) {
            enseignantId = compte.getEnseignantId();
        } else if (compte.getRole() == RoleCompte.ETUDIANT) {
            etudiantId = compte.getEtudiantId();
        } else {
            acces.exigerAdmin();
        }
        return service.lister(etudiantId, enseignantId, entrepriseId, statut);
    }

    @GetMapping("/{id}")
    public StageResponse consulter(@PathVariable("id") Long id) {
        acces.stageAccessible(id);
        return service.consulter(id);
    }

    @PostMapping
    public ResponseEntity<StageResponse> creer(@Valid @RequestBody StageRequest request) {
        acces.exigerAdmin();
        StageResponse response = service.creer(request);
        return ResponseEntity.created(URI.create("/api/stages/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public StageResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody StageRequest request) {
        acces.exigerAdmin();
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/enseignant")
    public StageResponse affecterEnseignant(@PathVariable("id") Long id,
                                           @Valid @RequestBody AffectationEnseignantRequest request) {
        acces.exigerAdmin();
        return service.affecterEnseignant(id, request.enseignantId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        acces.exigerAdmin();
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
