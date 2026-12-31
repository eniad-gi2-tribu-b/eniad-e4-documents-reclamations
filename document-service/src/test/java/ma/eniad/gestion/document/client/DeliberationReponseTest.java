package ma.eniad.gestion.document.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import ma.eniad.gestion.document.pv.LignePv;
import ma.eniad.gestion.document.pv.NoteElement;
import ma.eniad.gestion.document.pv.PvData;
import ma.eniad.gestion.document.pv.StatutPv;
import ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException;
import org.junit.jupiter.api.Test;

class DeliberationReponseTest {

    private static final List<DeliberationReponse.Ligne> LIGNES = List.of(
            new DeliberationReponse.Ligne("200101", "BÉNALI", "Zoé", new BigDecimal("11.38"), "VALIDE", List.of(
                    new DeliberationReponse.Note("AIIR2505", new BigDecimal("7.00"), "COMPENSE", BigDecimal.ONE))));

    private static DeliberationReponse reponse(String statut, String annee,
                                               List<DeliberationReponse.Ligne> lignes) {
        return new DeliberationReponse(statut, annee, null, null, null, null, null, lignes);
    }

    @Test
    void convertitVersPvData() {
        PvData pv = reponse("DEFINITIF", "2025-2026", LIGNES).versPvData(5L);

        assertThat(pv.pvId()).isEqualTo(5L);
        assertThat(pv.jury()).isEmpty();
        assertThat(pv.lignes()).containsExactly(new LignePv("200101", "BÉNALI", "Zoé", new BigDecimal("11.38"),
                "VALIDE", List.of(new NoteElement("AIIR2505", new BigDecimal("7.00"), "COMPENSE", BigDecimal.ONE))));
    }

    @Test
    void seulDefinitifDonneUnPvDefinitif() {
        assertThat(reponse("DEFINITIF", "2025-2026", LIGNES).versPvData(5L).statut()).isEqualTo(StatutPv.DEFINITIF);
        assertThat(reponse("DELIBERE", "2025-2026", LIGNES).versPvData(5L).statut()).isEqualTo(StatutPv.PROVISOIRE);
        assertThat(reponse("PROVISOIRE", "2025-2026", LIGNES).versPvData(5L).statut())
                .isEqualTo(StatutPv.PROVISOIRE);
    }

    @Test
    void refuseUneReponseSansChampIndispensable() {
        refusee(reponse("INCONNU", "2025-2026", LIGNES), "statutPv");
        refusee(reponse(null, "2025-2026", LIGNES), "statutPv");
        refusee(reponse("DEFINITIF", null, LIGNES), "anneeUniversitaire");
        refusee(reponse("DEFINITIF", "2025/2026", LIGNES), "anneeUniversitaire");
        refusee(reponse("DEFINITIF", "2025-2026", null), "lignes");
    }

    private static void refusee(DeliberationReponse reponse, String champ) {
        assertThatThrownBy(() -> reponse.versPvData(5L))
                .isInstanceOf(NotesServiceIndisponibleException.class)
                .hasMessageContaining("'" + champ + "'");
    }
}
