package ma.eniad.gestion.document.archive;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClotureAnneeRepository extends JpaRepository<ClotureAnnee, String> {

    // Requête SQL directe : ne dépend pas de l'entité Document (encore sur une autre branche).
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "UPDATE document SET archive = TRUE WHERE annee_universitaire = :annee", nativeQuery = true)
    int archiverDocuments(@Param("annee") String annee);
}
