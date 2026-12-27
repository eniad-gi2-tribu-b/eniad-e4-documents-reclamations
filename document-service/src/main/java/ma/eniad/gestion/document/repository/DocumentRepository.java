package ma.eniad.gestion.document.repository;

import java.util.UUID;
import ma.eniad.gestion.document.entity.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<DocumentEntity, UUID> {
}