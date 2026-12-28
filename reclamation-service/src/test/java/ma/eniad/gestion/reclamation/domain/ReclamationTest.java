
package ma.eniad.gestion.reclamation.domain;

import ma.eniad.gestion.reclamation.web.error.DecisionDejaPriseException;
import ma.eniad.gestion.reclamation.web.error.DecisionReclamationInvalideException;
import ma.eniad.gestion.reclamation.web.error.TransitionReclamationInvalideException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReclamationTest {

    private Reclamation reclamation;

    private static final Instant DATE_DEPOT =
            Instant.parse("2026-12-21T09:00:00Z");

    private static final Instant DATE_DECISION =
            DATE_DEPOT.plus(2, ChronoUnit.DAYS);

    @BeforeEach
    void setUp() {

        reclamation = new Reclamation(
                "123456",
                100L,
                "AIIR2505",
                new BigDecimal("9.50"),
                "Je demande une vérification de ma note.",
                null,
                "ens042",
                DATE_DEPOT,
                DATE_DEPOT.plus(5, ChronoUnit.DAYS)
        );
    }

    @Test
    void uneNouvelleReclamationEstDeposee() {

        assertThat(reclamation.getStatut())
                .isEqualTo(Statut.DEPOSEE);
    }

    @Test
    void prendreEnChargeChangeLeStatutEnCours() {

        reclamation.prendreEnCharge();

        assertThat(reclamation.getStatut())
                .isEqualTo(Statut.EN_COURS);
    }

    @Test
    void prendreEnChargeDeuxFoisEstInterdit() {

        reclamation.prendreEnCharge();

        assertThatThrownBy(() -> reclamation.prendreEnCharge())
                .isInstanceOf(TransitionReclamationInvalideException.class);
    }

    @Test
    void accepterUneReclamationAvecUneNouvelleNoteValide() {

        reclamation.prendreEnCharge();

        reclamation.accepter(
                new BigDecimal("14.00"),
                "Après vérification, votre note est corrigée.",
                DATE_DECISION
        );

        assertThat(reclamation.getStatut())
                .isEqualTo(Statut.ACCEPTEE);

        assertThat(reclamation.getNouvelleNote())
                .isEqualByComparingTo("14.00");

        assertThat(reclamation.getReponse())
                .isEqualTo("Après vérification, votre note est corrigée.");

        assertThat(reclamation.getDateDecision())
                .isEqualTo(DATE_DECISION);
    }

    @Test
    void accepterSansPriseEnChargeEstInterdit() {

        assertThatThrownBy(() ->
                reclamation.accepter(
                        new BigDecimal("14.00"),
                        "Après vérification, la note est corrigée.",
                        DATE_DECISION
                )
        ).isInstanceOf(TransitionReclamationInvalideException.class);
    }

    @Test
    void accepterSansNouvelleNoteEstInterdit() {

        reclamation.prendreEnCharge();

        assertThatThrownBy(() ->
                reclamation.accepter(
                        null,
                        "Après vérification, la note est corrigée.",
                        DATE_DECISION
                )
        ).isInstanceOf(DecisionReclamationInvalideException.class);
    }

    @Test
    void accepterAvecUneNoteSuperieureA20EstInterdit() {

        reclamation.prendreEnCharge();

        assertThatThrownBy(() ->
                reclamation.accepter(
                        new BigDecimal("21"),
                        "Après vérification, la note est corrigée.",
                        DATE_DECISION
                )
        ).isInstanceOf(DecisionReclamationInvalideException.class);
    }

    @Test
    void accepterAvecUneNoteNegativeEstInterdit() {

        reclamation.prendreEnCharge();

        assertThatThrownBy(() ->
                reclamation.accepter(
                        new BigDecimal("-1"),
                        "Après vérification, la note est corrigée.",
                        DATE_DECISION
                )
        ).isInstanceOf(DecisionReclamationInvalideException.class);
    }

    @Test
    void accepterAvecLaMemeNoteEstInterdit() {

        reclamation.prendreEnCharge();

        assertThatThrownBy(() ->
                reclamation.accepter(
                        new BigDecimal("9.50"),
                        "Après vérification, la note est corrigée.",
                        DATE_DECISION
                )
        ).isInstanceOf(DecisionReclamationInvalideException.class);
    }

    @Test
    void accepterSansReponseEstInterdit() {

        reclamation.prendreEnCharge();

        assertThatThrownBy(() ->
                reclamation.accepter(
                        new BigDecimal("14"),
                        " ",
                        DATE_DECISION
                )
        ).isInstanceOf(DecisionReclamationInvalideException.class);
    }

    @Test
    void rejeterUneReclamationAvecUneReponseValide() {

        reclamation.prendreEnCharge();

        reclamation.rejeter(
                "Après vérification de votre copie, la note est correcte.",
                DATE_DECISION
        );

        assertThat(reclamation.getStatut())
                .isEqualTo(Statut.REJETEE);

        assertThat(reclamation.getReponse())
                .isEqualTo(
                        "Après vérification de votre copie, la note est correcte."
                );

        assertThat(reclamation.getDateDecision())
                .isEqualTo(DATE_DECISION);
    }

    @Test
    void rejeterAvecUneReponseTropCourteEstInterdit() {

        reclamation.prendreEnCharge();

        assertThatThrownBy(() ->
                reclamation.rejeter(
                        "Note correcte",
                        DATE_DECISION
                )
        ).isInstanceOf(DecisionReclamationInvalideException.class);
    }

    @Test
    void uneDecisionNePeutPasEtreModifiee() {

        reclamation.prendreEnCharge();

        reclamation.accepter(
                new BigDecimal("14"),
                "Après vérification, votre note est corrigée.",
                DATE_DECISION
        );

        assertThatThrownBy(() ->
                reclamation.rejeter(
                        "Après vérification de votre copie, la note est correcte.",
                        DATE_DECISION
                )
        ).isInstanceOf(DecisionDejaPriseException.class);
    }

    @Test
    void uneReclamationRejeteeNePeutPasEtreAcceptee() {

        reclamation.prendreEnCharge();

        reclamation.rejeter(
                "Après vérification de votre copie, la note est correcte.",
                DATE_DECISION
        );

        assertThatThrownBy(() ->
                reclamation.accepter(
                        new BigDecimal("14"),
                        "Après vérification, votre note est corrigée.",
                        DATE_DECISION
                )
        ).isInstanceOf(DecisionDejaPriseException.class);
    }
}
