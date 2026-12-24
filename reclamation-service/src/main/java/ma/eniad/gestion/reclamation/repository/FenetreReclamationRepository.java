package ma.eniad.gestion.reclamation.repository;

import ma.eniad.gestion.reclamation.domain.FenetreReclamation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FenetreReclamationRepository extends JpaRepository<FenetreReclamation, Long> {

    
    List<FenetreReclamation> findByAnneeUniversitaire(String anneeUniversitaire);
}