package ma.eniad.gestion.reclamation.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Corps de POST /api/reclamations. */
@Schema(description = "Demande de dépôt d'une réclamation")
public record ReclamationCreation(
        @Schema(description = "Identifiant du PV contesté", example = "1")
        @NotNull Long pvId,
        @Schema(description = "Code de l'élément contesté", example = "AIIR2505")
        @NotBlank @Size(max = 20) String elementCode,
        @Schema(description = "Motif de la réclamation, de 20 à 2000 caractères",
                example = "Je demande la vérification de ma note de recherche opérationnelle.")
        @NotBlank @Size(min = 20, max = 2000) String motif,
        @Schema(description = "Pièce jointe éventuelle (document-service)", nullable = true,
                example = "0c5d7e2a-1b3f-4a6c-8d9e-4f5a6b7c8d90")
        UUID pieceJointeDocumentId) {
}
