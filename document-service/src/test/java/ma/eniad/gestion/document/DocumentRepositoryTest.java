package ma.eniad.gestion.document;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("local")
class DocumentRepositoryTest {

    @Autowired
    DocumentRepository repository;

    @Test
    void retourneLaDerniereVersion() {
        repository.save(pv(1));
        repository.save(pv(2));

        Document dernier = repository
                .findFirstByTypeAndPvIdOrderByVersionDesc(TypeDocument.PV_PROVISOIRE, 999L)
                .orElseThrow();

        assertEquals(2, dernier.getVersion());
    }

    private Document pv(int version) {
        return new Document(TypeDocument.PV_PROVISOIRE, "2025/2026", 999L, version,
                "pv.pdf", "application/pdf", 10, "a".repeat(64),
                "test/999/" + version + ".pdf", "test");
    }
}