package ma.eniad.gestion.reclamation.repository;

import ma.eniad.gestion.reclamation.domain.FenetreReclamation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("local")
class FenetreReclamationRepositoryTest {

    private static final Instant OUVERTURE = Instant.parse("2026-12-20T10:30:00Z");
    private static final Instant LIMITE = Instant.parse("2026-12-22T10:30:00Z");

    @Autowired
    private FenetreReclamationRepository repository;

    private FenetreReclamation fenetre(Long pvId, String annee) {
        return new FenetreReclamation(pvId, annee, "S2", OUVERTURE, LIMITE, "PROVISOIRE");
    }

    @Test
    void enregistreEtRelitUneFenetre() {
        repository.saveAndFlush(fenetre(9001L, "2025-2026"));

        assertThat(repository.findById(9001L)).get().satisfies(f -> {
            assertThat(f.getAnneeUniversitaire()).isEqualTo("2025-2026");
            assertThat(f.getSemestreCode()).isEqualTo("S2");
            assertThat(f.getDateOuverture()).isEqualTo(OUVERTURE);
            assertThat(f.getDateLimite()).isEqualTo(LIMITE);
            assertThat(f.getStatutPv()).isEqualTo("PROVISOIRE");
        });
    }

    @Test
    void retrouveLesFenetresDUneAnnee() {
        repository.saveAndFlush(fenetre(9001L, "2025-2026"));
        repository.saveAndFlush(fenetre(9002L, "2025-2026"));
        repository.saveAndFlush(fenetre(9003L, "2024-2025"));

        assertThat(repository.findByAnneeUniversitaire("2025-2026"))
                .extracting(FenetreReclamation::getPvId)
                .containsExactlyInAnyOrder(9001L, 9002L);
    }

    @Test
    void metsAJourLaFenetreExistante() {
        repository.saveAndFlush(fenetre(9001L, "2025-2026"));

        FenetreReclamation f = repository.findById(9001L).orElseThrow();
        f.mettreAJour(Instant.parse("2026-12-30T00:00:00Z"), "DEFINITIF");
        repository.saveAndFlush(f);

        assertThat(repository.findById(9001L)).get()
                .satisfies(m -> assertThat(m.getStatutPv()).isEqualTo("DEFINITIF"));
    }
}