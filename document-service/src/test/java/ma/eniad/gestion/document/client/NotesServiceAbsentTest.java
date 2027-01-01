package ma.eniad.gestion.document.client;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {"eniad.clients.mode=feign", "eniad.clients.notes.url="})
@ActiveProfiles("local")
class NotesServiceAbsentTest {

    @Autowired
    private NotesClient notes;

    @Test
    void notesServiceAbsentDeLAnnuaireDonneIndisponible() {
        assertThatThrownBy(() -> notes.deliberation(7L)).isInstanceOf(NotesServiceIndisponibleException.class);
    }
}
