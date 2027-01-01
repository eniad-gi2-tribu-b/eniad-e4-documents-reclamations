package ma.eniad.gestion.reclamation.repository;

import ma.eniad.gestion.reclamation.domain.Reclamation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ReclamationRepository
        extends JpaRepository<Reclamation, Long>, JpaSpecificationExecutor<Reclamation> {

    boolean existsByEtudiantNumeroAndPvIdAndElementCode(String etudiantNumero, Long pvId, String elementCode);

    Page<Reclamation> findByEtudiantNumero(String etudiantNumero, Pageable pageable);
}