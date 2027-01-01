package ma.eniad.gestion.document.repository;

import java.util.Optional;
import java.util.UUID;
import ma.eniad.gestion.document.domain.Document;
import ma.eniad.gestion.document.domain.TypeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    /** Dernière version enregistrée d'un PV, pour un type donné. */
    Optional<Document> findFirstByTypeAndPvIdOrderByVersionDesc(TypeDocument type, Long pvId);
}
