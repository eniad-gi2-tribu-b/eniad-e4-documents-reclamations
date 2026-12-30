package ma.eniad.gestion.reclamation.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Corps de POST /api/reclamations/{id}/decision. */
public record DecisionRequete(
        @NotNull Choix decision,
        BigDecimal nouvelleNote,
        @NotBlank @Size(max = 2000) String reponse) {

    public enum Choix { ACCEPTEE, REJETEE }
}
