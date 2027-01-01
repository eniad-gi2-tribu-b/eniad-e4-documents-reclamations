package ma.eniad.gestion.document.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ma.eniad.gestion.document.pv.StatutPv;
import ma.eniad.gestion.document.web.error.PvIntrouvableException;
import org.junit.jupiter.api.Test;

class NotesClientSimuleTest {

    private final NotesClient notes = new NotesClientSimule();

    @Test
    void lePv1EstProvisoireEtLePv2Definitif() {
        assertThat(notes.deliberation(1L).statut()).isEqualTo(StatutPv.PROVISOIRE);
        assertThat(notes.deliberation(2L).statut()).isEqualTo(StatutPv.DEFINITIF);
    }

    @Test
    void lesDonneesSontToujoursLesMemes() {
        assertThat(notes.deliberation(1L)).isEqualTo(notes.deliberation(1L));
    }

    @Test
    void unAutrePvEstIntrouvable() {
        assertThatThrownBy(() -> notes.deliberation(99L)).isInstanceOf(PvIntrouvableException.class);
        assertThatThrownBy(() -> notes.deliberation(null)).isInstanceOf(PvIntrouvableException.class);
    }
}
