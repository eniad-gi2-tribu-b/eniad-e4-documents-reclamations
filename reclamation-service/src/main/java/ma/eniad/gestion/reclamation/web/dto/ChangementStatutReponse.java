package ma.eniad.gestion.reclamation.web.dto;

import java.time.Instant;
import ma.eniad.gestion.reclamation.domain.HistoriqueStatut;
import ma.eniad.gestion.reclamation.domain.Statut;

public record ChangementStatutReponse(Long reclamationId, Statut ancienStatut, Statut nouveauStatut,
                                      String auteur, Instant date) {

    public static ChangementStatutReponse from(HistoriqueStatut h) {
        return new ChangementStatutReponse(h.getReclamationId(), h.getAncienStatut(),
                h.getNouveauStatut(), h.getAuteur(), h.getDate());
    }
}