package ma.eniad.gestion.reclamation.repository;

import ma.eniad.gestion.reclamation.domain.HistoriqueStatut;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueStatutRepository extends JpaRepository<HistoriqueStatut, Long> {

    /** Historique d'une réclamation, du plus ancien au plus récent. */
    List<HistoriqueStatut> findByReclamationIdOrderByDateAsc(Long reclamationId);
}