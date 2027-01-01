package ma.eniad.gestion.reclamation.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Corps de POST /api/reclamations/{id}/decision. */
@Schema(description = "Décision de l'enseignant sur une réclamation")
public record DecisionRequete(
        @Schema(description = "ACCEPTEE ou REJETEE", example = "ACCEPTEE")
        @NotNull Choix decision,
        @Schema(description = "Nouvelle note, obligatoire si ACCEPTEE : entre 0 et 20 et différente de la note contestée",
                nullable = true, example = "12.0", minimum = "0", maximum = "20")
        BigDecimal nouvelleNote,
        @Schema(description = "Réponse motivée (au moins 20 caractères pour un rejet)",
                example = "Erreur de report, la note corrigée est 12.")
        @NotBlank @Size(max = 2000) String reponse) {

    public enum Choix { ACCEPTEE, REJETEE }
}