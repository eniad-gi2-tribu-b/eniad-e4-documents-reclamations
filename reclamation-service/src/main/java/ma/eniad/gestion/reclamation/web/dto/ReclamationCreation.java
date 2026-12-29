package ma.eniad.gestion.reclamation.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Corps de POST /api/reclamations. */
public record ReclamationCreation(
        @NotNull Long pvId,
        @NotBlank @Size(max = 20) String elementCode,
        @NotBlank @Size(min = 20, max = 2000) String motif,
        UUID pieceJointeDocumentId) {
}
