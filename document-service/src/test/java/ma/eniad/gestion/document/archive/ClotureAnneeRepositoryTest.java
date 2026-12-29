package ma.eniad.gestion.document.archive;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("local")
class ClotureAnneeRepositoryTest {

    @Autowired
    private ClotureAnneeRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void enregistre_une_cloture() {
        repository.saveAndFlush(new ClotureAnnee("2025-2026", "direction01", 42));
        entityManager.clear();

        var cloture = repository.findById("2025-2026").orElseThrow();
        assertThat(cloture.getClotureePar()).isEqualTo("direction01");
        assertThat(cloture.getNombreDocuments()).isEqualTo(42);
        assertThat(cloture.getDateCloture()).isNotNull();
    }

    @Test
    void refuse_de_cloturer_deux_fois_la_meme_annee() {
        repository.saveAndFlush(new ClotureAnnee("2025-2026", "direction01", 42));
        entityManager.clear();

        assertThatThrownBy(() -> repository.saveAndFlush(new ClotureAnnee("2025-2026", "direction02", 1)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
