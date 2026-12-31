package tn.iit.gestionstages.presentation.rest.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.application.dto.request.EnseignantRequest;
import tn.iit.gestionstages.application.dto.response.EnseignantResponse;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.FabriqueEntites;
import tn.iit.gestionstages.service.CompteService;
import tn.iit.gestionstages.service.EnseignantService;

@RestController
@RequestMapping("/api/enseignants")
public class EnseignantController {
    private final EnseignantService service;
    private final CompteService compteService;

    public EnseignantController(EnseignantService service, CompteService compteService) {
        this.service = service;
        this.compteService = compteService;
    }

    @GetMapping
    public List<EnseignantResponse> lister() {
        return service.obtenirTous().stream().map(EnseignantResponse::depuis).toList();
    }

    @GetMapping("/{id}")
    public EnseignantResponse consulter(@PathVariable("id") Long id) {
        return EnseignantResponse.depuis(service.obtenirParId(id));
    }

    @PostMapping
    public ResponseEntity<EnseignantResponse> creer(@Valid @RequestBody EnseignantRequest request) {
        Enseignant cree = service.creer(FabriqueEntites.enseignant(request.nom(), request.prenom(), request.email()));
        if (!compteService.existeParEmail(cree.getEmail())) {
            compteService.creerPourEnseignant(cree, CompteService.MOT_DE_PASSE_DEFAUT);
        }
        EnseignantResponse response = EnseignantResponse.depuis(cree);
        return ResponseEntity.created(URI.create("/api/enseignants/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public EnseignantResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody EnseignantRequest request) {
        return EnseignantResponse.depuis(service.modifier(id,
                FabriqueEntites.enseignant(request.nom(), request.prenom(), request.email())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
