package ma.eniad.gestion.document.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityManager;
import java.time.Instant;
import ma.eniad.gestion.document.domain.Document;
import ma.eniad.gestion.document.domain.TypeDocument;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("local")
class DocumentRepositoryTest {

    private static final Long PV = 990001L;
    private static final Instant DATE = Instant.parse("2026-12-20T10:15:00Z");

    @Autowired
    private DocumentRepository repository;

    @Autowired
    private EntityManager entityManager;

    private static Document unDocument(TypeDocument type, Long pvId, int version) {
        return new Document(type, "2025-2026", pvId, null, version, "PV_" + pvId + "_v" + version + ".pdf",
                "application/pdf", 184320L, "a".repeat(64), type + "/" + pvId + "/" + version + ".pdf",
                DATE, "scolarite01");
    }

    @Test
    void enregistre_et_relit_toutes_les_colonnes() {
        Document document = new Document(TypeDocument.PIECE_RECLAMATION, "2025-2026", PV, "123456", 1,
                "justificatif.pdf", "application/pdf", 102400L, "b".repeat(64), "PIECE_RECLAMATION/1/1.pdf",
                DATE, "123456");
        assertThat(document.getId()).isNull();
        repository.saveAndFlush(document);
        entityManager.clear();

        Document lu = repository.findById(document.getId()).orElseThrow();
        assertThat(lu).usingRecursiveComparison().isEqualTo(document);
        assertThat(lu.isArchive()).isFalse();
    }

    @Test
    void trouve_la_derniere_version_du_bon_type_et_du_bon_pv() {
        repository.saveAndFlush(unDocument(TypeDocument.PV_PROVISOIRE, PV, 1));
        repository.saveAndFlush(unDocument(TypeDocument.PV_PROVISOIRE, PV, 2));
        repository.saveAndFlush(unDocument(TypeDocument.PV_DEFINITIF, PV, 1));
        repository.saveAndFlush(unDocument(TypeDocument.PV_PROVISOIRE, PV + 1, 7));

        assertThat(repository.findFirstByTypeAndPvIdOrderByVersionDesc(TypeDocument.PV_PROVISOIRE, PV))
                .map(Document::getVersion).contains(2);
        assertThat(repository.findFirstByTypeAndPvIdOrderByVersionDesc(TypeDocument.PV_DEFINITIF, PV))
                .map(Document::getVersion).contains(1);
        assertThat(repository.findFirstByTypeAndPvIdOrderByVersionDesc(TypeDocument.PV_DEFINITIF, PV + 1))
                .isEmpty();
    }

    @Test
    void refuse_deux_fois_la_meme_version_d_un_pv_provisoire() {
        repository.saveAndFlush(unDocument(TypeDocument.PV_PROVISOIRE, PV, 1));

        assertThatThrownBy(() -> repository.saveAndFlush(unDocument(TypeDocument.PV_PROVISOIRE, PV, 1)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void refuse_deux_fois_la_meme_version_d_un_pv_definitif() {
        repository.saveAndFlush(unDocument(TypeDocument.PV_DEFINITIF, PV, 1));

        assertThatThrownBy(() -> repository.saveAndFlush(unDocument(TypeDocument.PV_DEFINITIF, PV, 1)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void l_unicite_ne_concerne_pas_les_autres_types() {
        repository.saveAndFlush(unDocument(TypeDocument.PIECE_RECLAMATION, PV, 1));
        repository.saveAndFlush(unDocument(TypeDocument.PIECE_RECLAMATION, PV, 1));

        assertThat(repository.findAll()).filteredOn(d -> PV.equals(d.getPvId())).hasSize(2);
    }
}
