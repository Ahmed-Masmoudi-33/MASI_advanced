package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.AvancementRequest;
import tn.iit.gestionstages.application.dto.response.AvancementResponse;
import tn.iit.gestionstages.application.service.AvancementApiService;
import tn.iit.gestionstages.entity.RoleCompte;
import tn.iit.gestionstages.entity.StatutAvancement;
import tn.iit.gestionstages.security.AccesMetier;
import tn.iit.gestionstages.security.CompteDetails;
import tn.iit.gestionstages.security.SecurityUtils;

@RestController
@RequestMapping("/api/avancements")
public class AvancementController {
    private final AvancementApiService service;
    private final AccesMetier acces;

    public AvancementController(AvancementApiService service, AccesMetier acces) {
        this.service = service;
        this.acces = acces;
    }

    @GetMapping
    public List<AvancementResponse> lister(
            @RequestParam(name = "stageId", required = false) Long stageId,
            @RequestParam(name = "etudiantId", required = false) Long etudiantId,
            @RequestParam(name = "enseignantId", required = false) Long enseignantId,
            @RequestParam(name = "statut", required = false) StatutAvancement statut) {
        CompteDetails compte = SecurityUtils.requireCompte();
        if (compte.getRole() == RoleCompte.ENSEIGNANT) {
            enseignantId = compte.getEnseignantId();
        } else if (compte.getRole() == RoleCompte.ETUDIANT) {
            etudiantId = compte.getEtudiantId();
        }
        return service.lister(stageId, etudiantId, enseignantId, statut);
    }

    @GetMapping("/{id}")
    public AvancementResponse consulter(@PathVariable("id") Long id) {
        AvancementResponse response = service.consulter(id);
        acces.stageAccessible(response.stageId());
        return response;
    }

    @PostMapping
    public ResponseEntity<AvancementResponse> creer(@Valid @RequestBody AvancementRequest request) {
        acces.exigerEtudiantDuStage(request.stageId());
        AvancementResponse response = service.creer(request);
        return ResponseEntity.created(URI.create("/api/avancements/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public AvancementResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody AvancementRequest request) {
        acces.exigerEtudiantDuStage(request.stageId());
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/validation")
    public AvancementResponse valider(@PathVariable("id") Long id) {
        AvancementResponse existant = service.consulter(id);
        acces.exigerEnseignantDuStage(existant.stageId());
        return service.valider(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        AvancementResponse existant = service.consulter(id);
        acces.exigerEtudiantDuStage(existant.stageId());
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
