package ma.eniad.gestion.reclamation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ma.eniad.gestion.reclamation.client.NotesClientSimule;
import ma.eniad.gestion.reclamation.client.ReferentielClientSimule;
import ma.eniad.gestion.reclamation.config.UtilisateurCourantProvisoire;
import ma.eniad.gestion.reclamation.domain.FenetreReclamation;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;
import ma.eniad.gestion.reclamation.event.ReclamationEventPublisher;
import ma.eniad.gestion.reclamation.repository.FenetreReclamationRepository;
import ma.eniad.gestion.reclamation.repository.HistoriqueStatutRepository;
import ma.eniad.gestion.reclamation.repository.ReclamationRepository;
import ma.eniad.gestion.reclamation.web.dto.DecisionRequete;
import ma.eniad.gestion.reclamation.web.dto.ReclamationCreation;
import ma.eniad.gestion.reclamation.web.error.AccesRefuseException;
import ma.eniad.gestion.reclamation.web.error.ReclamationHorsDelaiException;
import ma.eniad.gestion.reclamation.web.error.ReponseReclamationHorsDelaiException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ReclamationServiceTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-24T10:00:00Z");

    private final ReclamationRepository reclamations = mock(ReclamationRepository.class);
    private final HistoriqueStatutRepository historique = mock(HistoriqueStatutRepository.class);
    private final FenetreReclamationRepository fenetres = mock(FenetreReclamationRepository.class);
    private final ReclamationEventPublisher evenements = mock(ReclamationEventPublisher.class);
    private final ReclamationCreation demande =
            new ReclamationCreation(1L, "AIIR2505", "Je demande la vérification de ma note.", null);
    private Reclamation existante;

    @BeforeEach
    void preparer() {
        existante = new Reclamation("123456", 1L, "AIIR2505", new BigDecimal("9.50"), demande.motif(), null,
                "ens042", MAINTENANT, MAINTENANT.plusSeconds(3600));
        ReflectionTestUtils.setField(existante, "id", 15L);
        when(reclamations.findById(15L)).thenReturn(Optional.of(existante));
    }

    private ReclamationService service(String numero, String matricule, String roles) {
        return new ReclamationService(reclamations, historique, fenetres, new NotesClientSimule(),
                new ReferentielClientSimule(), evenements,
                new UtilisateurCourantProvisoire(numero, matricule, "", roles),
                Clock.fixed(MAINTENANT, ZoneOffset.UTC), 5L);
    }

    private void fenetre(Instant limite) {
        when(fenetres.findById(1L)).thenReturn(Optional.of(new FenetreReclamation(
                1L, "2026-2027", "S1", MAINTENANT.minusSeconds(7200), limite, "PROVISOIRE")));
    }

    @Test
    void depotDansLaFenetre() {
        fenetre(MAINTENANT.plusSeconds(3600));
        when(reclamations.save(any(Reclamation.class))).thenAnswer(appel -> {
            Reclamation r = appel.getArgument(0);
            ReflectionTestUtils.setField(r, "id", 16L);
            return r;
        });

        var reponse = service("123456", "", "ETUDIANT").deposer(demande);

        assertThat(reponse.statut()).isEqualTo(Statut.DEPOSEE);
        assertThat(reponse.enseignantMatricule()).isEqualTo("ens042");
        verify(evenements).publierDeposee(any());
    }

    @Test
    void depotHorsDelaiRefuse() {
        fenetre(MAINTENANT.minusSeconds(60));

        assertThatThrownBy(() -> service("123456", "", "ETUDIANT").deposer(demande))
                .isInstanceOf(ReclamationHorsDelaiException.class);
        verify(evenements, never()).publierDeposee(any());
    }

    @Test
    void priseEnChargePuisAcceptation() {
        var service = service("", "ens042", "ENSEIGNANT");

        service.prendreEnCharge(15L);
        var reponse = service.decider(15L,
                new DecisionRequete(DecisionRequete.Choix.ACCEPTEE, new BigDecimal("12"), "Erreur de report."));

        assertThat(reponse.statut()).isEqualTo(Statut.ACCEPTEE);
        verify(evenements).publierAcceptee(any());
    }

    @Test
    void unAutreEnseignantEstRefuse() {
        assertThatThrownBy(() -> service("", "ens017", "ENSEIGNANT").prendreEnCharge(15L))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void priseEnChargeHorsDelaiRefusee() {
        ReflectionTestUtils.setField(
            existante,
            "dateLimiteReponse",
            MAINTENANT.minusSeconds(1)
        );

        assertThatThrownBy(() -> service("", "ens042", "ENSEIGNANT").prendreEnCharge(15L)).isInstanceOf(ReponseReclamationHorsDelaiException.class);
    }
}
