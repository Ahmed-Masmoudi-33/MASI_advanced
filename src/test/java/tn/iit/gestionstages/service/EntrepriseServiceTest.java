package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.repository.EntrepriseRepository;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    private EntrepriseService entrepriseService;

    @BeforeEach
    void initialiserService() {
        entrepriseService = new EntrepriseService(entrepriseRepository);
    }

    @Test
    void creerEntrepriseQuandEmailDisponible() {
        Entreprise entreprise = DonneesServiceTest.entreprise("entreprise@example.test");
        when(entrepriseRepository.existsByEmail(entreprise.getEmail())).thenReturn(false);
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        assertThat(entrepriseService.creer(entreprise)).isSameAs(entreprise);
    }

    @Test
    void refuseCreationAvecEmailDejaUtilise() {
        Entreprise entreprise = DonneesServiceTest.entreprise("deja-utilise@example.test");
        when(entrepriseRepository.existsByEmail(entreprise.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> entrepriseService.creer(entreprise))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cet email est déjà utilisé par une autre entreprise.");
    }

    @Test
    void autoriseConservationEmailEtRefuseEmailDejaUtiliseLorsModification() {
        Long id = 4L;
        Entreprise enregistree = DonneesServiceTest.avecId(
                DonneesServiceTest.entreprise("ancien@example.test"), id);
        when(entrepriseRepository.findById(id)).thenReturn(Optional.of(enregistree));
        when(entrepriseRepository.existsByEmailAndIdNot("ancien@example.test", id)).thenReturn(false);
        when(entrepriseRepository.save(enregistree)).thenReturn(enregistree);

        Entreprise demande = DonneesServiceTest.entreprise("ancien@example.test");
        demande.setNom("Nouveau nom");
        assertThat(entrepriseService.modifier(id, demande).getNom()).isEqualTo("Nouveau nom");

        when(entrepriseRepository.existsByEmailAndIdNot("pris@example.test", id)).thenReturn(true);
        assertThatThrownBy(() -> entrepriseService.modifier(id, DonneesServiceTest.entreprise("pris@example.test")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cet email est déjà utilisé par une autre entreprise.");
    }

    @Test
    void consulteListeEtParIdentifiantEtSupprime() {
        Entreprise entreprise = DonneesServiceTest.avecId(
                DonneesServiceTest.entreprise("lecture@example.test"), 2L);
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));

        assertThat(entrepriseService.obtenirToutes()).containsExactly(entreprise);
        assertThat(entrepriseService.obtenirParId(2L)).isSameAs(entreprise);
        entrepriseService.supprimer(2L);
        verify(entrepriseRepository).delete(entreprise);
    }

    @Test
    void leveErreurQuandEntrepriseIntrouvable() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> entrepriseService.obtenirParId(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void refuseModificationEtSuppressionDUneEntrepriseIntrouvable() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> entrepriseService.modifier(
                99L, DonneesServiceTest.entreprise("absent@example.test")))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> entrepriseService.supprimer(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
