package ma.eniad.gestion.reclamation.service;

import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;
import org.springframework.data.jpa.domain.Specification;

//Filtres combinables de la liste des réclamations. Un paramètre null n'ajoute aucune condition. */
public final class ReclamationSpecifications {

    private ReclamationSpecifications() {
    }

    /**
     * @param enRetardA si non null : seulement les réclamations encore ouvertes (DEPOSEE ou EN_COURS)
     *                  dont la date limite de réponse est passée à cet instant
     */
    public static Specification<Reclamation> filtrer(Long pvId, Statut statut, String elementCode,
                                                     String enseignantMatricule, Instant enRetardA) {
        return (root, query, cb) -> {
            List<Predicate> predicats = new ArrayList<>();
            if (pvId != null) {
                predicats.add(cb.equal(root.get("pvId"), pvId));
            }
            if (statut != null) {
                predicats.add(cb.equal(root.get("statut"), statut));
            }
            if (elementCode != null && !elementCode.isBlank()) {
                predicats.add(cb.equal(root.get("elementCode"), elementCode));
            }
            if (enseignantMatricule != null) {
                predicats.add(cb.equal(root.get("enseignantMatricule"), enseignantMatricule));
            }
            if (enRetardA != null) {
                predicats.add(root.get("statut").in(Statut.DEPOSEE, Statut.EN_COURS));
                predicats.add(cb.lessThan(root.<Instant>get("dateLimiteReponse"), enRetardA));
            }
            return cb.and(predicats.toArray(new Predicate[0]));
        };
    }
}