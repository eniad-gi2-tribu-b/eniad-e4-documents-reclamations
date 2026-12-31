package ma.eniad.gestion.document.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import ma.eniad.gestion.document.pv.LignePv;
import ma.eniad.gestion.document.pv.NoteElement;
import ma.eniad.gestion.document.pv.PvData;
import ma.eniad.gestion.document.pv.StatutPv;
import ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException;
import ma.eniad.gestion.document.web.error.PvNonPublieException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DeliberationReponseTest {

    private static final LocalDate DATE = LocalDate.of(2026, 6, 24);
    private static final List<DeliberationReponse.Ligne> LIGNES = List.of(
            new DeliberationReponse.Ligne("123456", "BÉNALI", "Zoé", new BigDecimal("11.38"), "VALIDE", null, List.of(
                    new DeliberationReponse.Note("AIIR2505", new BigDecimal("7.00"), "COMPENSE", null))));

    private static DeliberationReponse reponse(String statut, String annee,
                                               List<DeliberationReponse.Ligne> lignes) {
        return new DeliberationReponse(statut, null, annee, null, null, null, null, null, lignes, null);
    }

    @Test
    void convertitVersPvDataMemeAvecDesChampsVides() {
        PvData pv = reponse("DEFINITIF", "2025-2026", LIGNES).versPvData(5L, DATE);

        assertThat(pv.pvId()).isEqualTo(5L);
        assertThat(pv.dateEdition()).isEqualTo(DATE);
        assertThat(pv.session()).isNull();
        assertThat(pv.elements()).isEmpty();
        assertThat(pv.decisions()).isEmpty();
        assertThat(pv.lignes()).containsExactly(new LignePv("123456", "BÉNALI", "Zoé", new BigDecimal("11.38"),
                "VALIDE", null, List.of(new NoteElement("AIIR2505", new BigDecimal("7.00"), "COMPENSE", null))));
    }

    @Test
    void publieEstProvisoireEtDefinitifEstDefinitif() {
        assertThat(reponse("PUBLIE", "2025-2026", LIGNES).versPvData(5L, DATE).statut())
                .isEqualTo(StatutPv.PROVISOIRE);
        assertThat(reponse("DEFINITIF", "2025-2026", LIGNES).versPvData(5L, DATE).statut())
                .isEqualTo(StatutPv.DEFINITIF);
    }

    @ParameterizedTest
    @ValueSource(strings = {"IMPORTE", "VERIFIE", "DELIBERE"})
    void refuseUnPvPasEncorePublie(String statut) {
        assertThatThrownBy(() -> reponse(statut, "2025-2026", LIGNES).versPvData(5L, DATE))
                .isInstanceOf(PvNonPublieException.class).hasMessageContaining(statut);
    }

    @Test
    void refuseUneReponseSansChampIndispensable() {
        refusee(reponse("INCONNU", "2025-2026", LIGNES), "statut");
        refusee(reponse(null, "2025-2026", LIGNES), "statut");
        refusee(reponse("DEFINITIF", null, LIGNES), "anneeUniversitaire");
        refusee(reponse("DEFINITIF", "2025/2026", LIGNES), "anneeUniversitaire");
        refusee(reponse("DEFINITIF", "2025-2026", null), "lignes");
    }

    @Test
    void litLaDateDEdition() {
        assertThat(new PvReponse("2026-06-24").date(5L)).isEqualTo(DATE);
        assertThat(new PvReponse("2026-06-24T09:30:00Z").date(5L)).isEqualTo(DATE);
        assertThat(new PvReponse(null).date(5L)).isNull();
        assertThatThrownBy(() -> new PvReponse("24/06/2026").date(5L))
                .isInstanceOf(NotesServiceIndisponibleException.class).hasMessageContaining("dateEdition");
    }

    private static void refusee(DeliberationReponse reponse, String champ) {
        assertThatThrownBy(() -> reponse.versPvData(5L, DATE))
                .isInstanceOf(NotesServiceIndisponibleException.class)
                .hasMessageContaining("'" + champ + "'");
    }
}
