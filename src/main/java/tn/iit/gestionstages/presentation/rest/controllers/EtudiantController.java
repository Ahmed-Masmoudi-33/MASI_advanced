package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.EtudiantRequest;
import tn.iit.gestionstages.application.dto.response.EtudiantResponse;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.FabriqueEntites;
import tn.iit.gestionstages.service.CompteService;
import tn.iit.gestionstages.service.EtudiantService;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {
    private final EtudiantService service;
    private final CompteService compteService;

    public EtudiantController(EtudiantService service, CompteService compteService) {
        this.service = service;
        this.compteService = compteService;
    }

    @GetMapping
    public List<EtudiantResponse> lister() {
        return service.obtenirTous().stream().map(EtudiantResponse::depuis).toList();
    }

    @GetMapping("/{id}")
    public EtudiantResponse consulter(@PathVariable("id") Long id) {
        return EtudiantResponse.depuis(service.obtenirParId(id));
    }

    @PostMapping
    public ResponseEntity<EtudiantResponse> creer(@Valid @RequestBody EtudiantRequest request) {
        Etudiant cree = service.creer(FabriqueEntites.etudiant(request.nom(), request.prenom(), request.email()));
        if (!compteService.existeParEmail(cree.getEmail())) {
            compteService.creerPourEtudiant(cree, CompteService.MOT_DE_PASSE_DEFAUT);
        }
        EtudiantResponse response = EtudiantResponse.depuis(cree);
        return ResponseEntity.created(URI.create("/api/etudiants/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public EtudiantResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody EtudiantRequest request) {
        return EtudiantResponse.depuis(service.modifier(id,
                FabriqueEntites.etudiant(request.nom(), request.prenom(), request.email())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
