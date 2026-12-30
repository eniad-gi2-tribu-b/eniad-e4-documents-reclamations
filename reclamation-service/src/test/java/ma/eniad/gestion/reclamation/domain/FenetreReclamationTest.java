package ma.eniad.gestion.reclamation.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class FenetreReclamationTest {

    private static final Instant OUVERTURE = Instant.parse("2026-12-20T10:30:00Z");
    private static final Instant LIMITE = Instant.parse("2026-12-22T10:30:00Z");

    private FenetreReclamation fenetre(String statutPv) {
        return new FenetreReclamation(1L, "2025-2026", "S2", OUVERTURE, LIMITE, statutPv);
    }

    @Test
    void ouverteEntreOuvertureEtDateLimite() {
        var f = fenetre("PROVISOIRE");
        assertThat(f.estOuverteA(Instant.parse("2026-12-21T09:00:00Z"))).isTrue();
        assertThat(f.estOuverteA(OUVERTURE)).isTrue();
        assertThat(f.estOuverteA(LIMITE)).isFalse();
        assertThat(f.estOuverteA(LIMITE.minusSeconds(1))).isTrue();
    }

    @Test
    void fermeeAvantOuvertureEtApresLaDateLimite() {
        var f = fenetre("PROVISOIRE");
        assertThat(f.estOuverteA(OUVERTURE.minusSeconds(1))).isFalse();
        assertThat(f.estOuverteA(LIMITE.plusSeconds(1))).isFalse();
    }

    @Test
    void fermeeSiLePvNEstPasProvisoire() {
        assertThat(fenetre("DEFINITIF").estOuverteA(Instant.parse("2026-12-21T09:00:00Z"))).isFalse();
    }

    @Test
    void mettreAJourChangeLaDateLimiteEtLeStatut() {
        var f = fenetre("PROVISOIRE");
        f.mettreAJour(Instant.parse("2026-12-30T00:00:00Z"), "DEFINITIF");
        assertThat(f.getStatutPv()).isEqualTo("DEFINITIF");
        assertThat(f.getDateLimite()).isEqualTo(Instant.parse("2026-12-30T00:00:00Z"));
    }
}