package ma.eniad.gestion.reclamation.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import ma.eniad.gestion.reclamation.domain.FenetreReclamation;

@Schema(description = "Fenêtre de dépôt des réclamations d'un PV")
public record FenetreReponse(
        @Schema(description = "Identifiant du PV", example = "1") Long pvId,
        @Schema(description = "Année universitaire", example = "2025-2026") String anneeUniversitaire,
        @Schema(description = "Code du semestre", example = "S2") String semestreCode,
        @Schema(description = "Ouverture du dépôt", example = "2026-12-20T10:30:00Z") Instant dateOuverture,
        @Schema(description = "Date limite de dépôt", example = "2026-12-22T10:30:00Z") Instant dateLimite,
        @Schema(description = "Statut du PV", example = "PROVISOIRE") String statutPv) {

    public static FenetreReponse from(FenetreReclamation f) {
        return new FenetreReponse(f.getPvId(), f.getAnneeUniversitaire(), f.getSemestreCode(),
                f.getDateOuverture(), f.getDateLimite(), f.getStatutPv());
    }
}