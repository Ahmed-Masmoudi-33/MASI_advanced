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
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.repository.EnseignantRepository;

@ExtendWith(MockitoExtension.class)
class EnseignantServiceTest {

    @Mock
    private EnseignantRepository enseignantRepository;

    private EnseignantService enseignantService;

    @BeforeEach
    void initialiserService() {
        enseignantService = new EnseignantService(enseignantRepository);
    }

    @Test
    void creerEnseignantQuandEmailDisponible() {
        Enseignant enseignant = DonneesServiceTest.enseignant("enseignant@example.test");
        when(enseignantRepository.existsByEmail(enseignant.getEmail())).thenReturn(false);
        when(enseignantRepository.save(enseignant)).thenReturn(enseignant);

        assertThat(enseignantService.creer(enseignant)).isSameAs(enseignant);
    }

    @Test
    void refuseCreationAvecEmailDejaUtilise() {
        Enseignant enseignant = DonneesServiceTest.enseignant("deja-utilise@example.test");
        when(enseignantRepository.existsByEmail(enseignant.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> enseignantService.creer(enseignant))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cet email est déjà utilisé par un autre enseignant.");
    }

    @Test
    void autoriseConservationEmailEtRefuseEmailDejaUtiliseLorsModification() {
        Long id = 4L;
        Enseignant enregistre = DonneesServiceTest.avecId(DonneesServiceTest.enseignant("ancien@example.test"), id);
        when(enseignantRepository.findById(id)).thenReturn(Optional.of(enregistre));
        when(enseignantRepository.existsByEmailAndIdNot("ancien@example.test", id)).thenReturn(false);
        when(enseignantRepository.save(enregistre)).thenReturn(enregistre);

        Enseignant modifie = DonneesServiceTest.enseignant("ancien@example.test");
        modifie.setNom("Nouveau nom");
        assertThat(enseignantService.modifier(id, modifie).getNom()).isEqualTo("Nouveau nom");

        when(enseignantRepository.existsByEmailAndIdNot("pris@example.test", id)).thenReturn(true);
        assertThatThrownBy(() -> enseignantService.modifier(id, DonneesServiceTest.enseignant("pris@example.test")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cet email est déjà utilisé par un autre enseignant.");
    }

    @Test
    void consulteListeEtParIdentifiantEtSupprime() {
        Enseignant enseignant = DonneesServiceTest.avecId(
                DonneesServiceTest.enseignant("lecture@example.test"), 2L);
        when(enseignantRepository.findAll()).thenReturn(List.of(enseignant));
        when(enseignantRepository.findById(2L)).thenReturn(Optional.of(enseignant));

        assertThat(enseignantService.obtenirTous()).containsExactly(enseignant);
        assertThat(enseignantService.obtenirParId(2L)).isSameAs(enseignant);
        enseignantService.supprimer(2L);
        verify(enseignantRepository).delete(enseignant);
    }

    @Test
    void leveErreurQuandEnseignantIntrouvable() {
        when(enseignantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enseignantService.obtenirParId(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void refuseModificationEtSuppressionDUnEnseignantIntrouvable() {
        when(enseignantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enseignantService.modifier(
                99L, DonneesServiceTest.enseignant("absent@example.test")))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> enseignantService.supprimer(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
