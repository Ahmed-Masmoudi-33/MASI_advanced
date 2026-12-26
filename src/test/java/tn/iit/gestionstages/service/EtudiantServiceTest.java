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
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.repository.EtudiantRepository;

@ExtendWith(MockitoExtension.class)
class EtudiantServiceTest {

    @Mock
    private EtudiantRepository etudiantRepository;

    private EtudiantService etudiantService;

    @BeforeEach
    void initialiserService() {
        etudiantService = new EtudiantService(etudiantRepository);
    }

    @Test
    void creerEtudiantQuandEmailDisponible() {
        Etudiant etudiant = DonneesServiceTest.etudiant("etudiant@example.test");
        when(etudiantRepository.existsByEmail(etudiant.getEmail())).thenReturn(false);
        when(etudiantRepository.save(etudiant)).thenReturn(etudiant);

        assertThat(etudiantService.creer(etudiant)).isSameAs(etudiant);
    }

    @Test
    void refuseCreationAvecEmailDejaUtilise() {
        Etudiant etudiant = DonneesServiceTest.etudiant("deja-utilise@example.test");
        when(etudiantRepository.existsByEmail(etudiant.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> etudiantService.creer(etudiant))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cet email est déjà utilisé par un autre étudiant.");
    }

    @Test
    void autoriseConservationEmailEtModifieEtudiant() {
        Long id = 4L;
        Etudiant enregistre = DonneesServiceTest.avecId(DonneesServiceTest.etudiant("ancien@example.test"), id);
        Etudiant demande = DonneesServiceTest.etudiant("ancien@example.test");
        demande.setNom("Nouveau nom");
        when(etudiantRepository.findById(id)).thenReturn(Optional.of(enregistre));
        when(etudiantRepository.existsByEmailAndIdNot(demande.getEmail(), id)).thenReturn(false);
        when(etudiantRepository.save(enregistre)).thenReturn(enregistre);

        Etudiant resultat = etudiantService.modifier(id, demande);

        assertThat(resultat.getNom()).isEqualTo("Nouveau nom");
        assertThat(resultat.getEmail()).isEqualTo("ancien@example.test");
    }

    @Test
    void refuseEmailUtiliseParUnAutreEtudiant() {
        Long id = 4L;
        Etudiant enregistre = DonneesServiceTest.avecId(DonneesServiceTest.etudiant("ancien@example.test"), id);
        Etudiant demande = DonneesServiceTest.etudiant("autre@example.test");
        when(etudiantRepository.findById(id)).thenReturn(Optional.of(enregistre));
        when(etudiantRepository.existsByEmailAndIdNot(demande.getEmail(), id)).thenReturn(true);

        assertThatThrownBy(() -> etudiantService.modifier(id, demande))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cet email est déjà utilisé par un autre étudiant.");
    }

    @Test
    void consulteListeEtEtudiantParIdentifiant() {
        Etudiant etudiant = DonneesServiceTest.etudiant("lecture@example.test");
        when(etudiantRepository.findAll()).thenReturn(List.of(etudiant));
        when(etudiantRepository.findById(2L)).thenReturn(Optional.of(etudiant));

        assertThat(etudiantService.obtenirTous()).containsExactly(etudiant);
        assertThat(etudiantService.obtenirParId(2L)).isSameAs(etudiant);
    }

    @Test
    void leveErreurQuandEtudiantIntrouvableEtSupprimeUnEtudiantExistant() {
        Etudiant etudiant = DonneesServiceTest.avecId(DonneesServiceTest.etudiant("suppression@example.test"), 3L);
        when(etudiantRepository.findById(3L)).thenReturn(Optional.of(etudiant));
        when(etudiantRepository.findById(99L)).thenReturn(Optional.empty());

        etudiantService.supprimer(3L);
        verify(etudiantRepository).delete(etudiant);
        assertThatThrownBy(() -> etudiantService.obtenirParId(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void refuseModificationEtSuppressionDUnEtudiantIntrouvable() {
        when(etudiantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> etudiantService.modifier(
                99L, DonneesServiceTest.etudiant("absent@example.test")))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> etudiantService.supprimer(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
