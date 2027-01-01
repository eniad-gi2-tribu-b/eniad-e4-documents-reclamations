package ma.eniad.gestion.reclamation.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class ClientsSimulesTest {

    private final NotesClient notes = new NotesClientSimule();
    private final ReferentielClient referentiel = new ReferentielClientSimule();

    @Test
    void noteConnueEstRetournee() {
        assertThat(notes.noteDe("123456", 1L, "AIIR2505")).contains(new BigDecimal("9.50"));
    }

    @Test
    void noteInconnueDonneVide() {
        assertThat(notes.noteDe("000000", 1L, "AIIR2505")).isEmpty();
    }

    @Test
    void noteDUnAutrePvDonneVide() {
        assertThat(notes.noteDe("123456", 2L, "AIIR2505")).isEmpty();
    }

    @Test
    void enseignantResponsableConnu() {
        assertThat(referentiel.enseignantResponsable("AIIR2505")).contains("ens042");
    }

    @Test
    void elementInconnuDonneVide() {
        assertThat(referentiel.enseignantResponsable("XXXX0000")).isEmpty();
    }
}