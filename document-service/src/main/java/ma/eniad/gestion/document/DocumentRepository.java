package ma.eniad.gestion.document;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, UUID> {
    Optional<Document> findFirstByTypeAndPvIdOrderByVersionDesc(TypeDocument type, Long pvId);
}