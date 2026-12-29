package ma.eniad.gestion.reclamation.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import ma.eniad.gestion.reclamation.domain.HistoriqueStatut;
import ma.eniad.gestion.reclamation.domain.Statut;

@Schema(description = "Un changement de statut d'une réclamation")
public record ChangementStatutReponse(
        @Schema(description = "Identifiant de la réclamation", example = "15") Long reclamationId,
        @Schema(description = "Statut précédent, vide pour le dépôt", nullable = true, example = "DEPOSEE")
                Statut ancienStatut,
        @Schema(description = "Nouveau statut", example = "EN_COURS") Statut nouveauStatut,
        @Schema(description = "Numéro ou matricule de la personne à l'origine du changement", example = "ens042")
                String auteur,
        @Schema(description = "Date du changement", example = "2026-12-22T10:00:00Z") Instant date) {

    public static ChangementStatutReponse from(HistoriqueStatut h) {
        return new ChangementStatutReponse(h.getReclamationId(), h.getAncienStatut(),
                h.getNouveauStatut(), h.getAuteur(), h.getDate());
    }
}