package ma.eniad.gestion.document.client;

import static org.assertj.core.api.Assertions.assertThat;

import ma.eniad.gestion.document.service.PvPreparationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("local")
class ProfilLocalTest {

    @Autowired
    private NotesClient notes;

    @Autowired
    private PvPreparationService preparation;

    @Test
    void leClientSimuleEstActifEnLocal() {
        assertThat(notes).isInstanceOf(NotesClientSimule.class);
        assertThat(preparation.preparer(1L, "scolarite01").contenu()).isNotEmpty();
    }
}
