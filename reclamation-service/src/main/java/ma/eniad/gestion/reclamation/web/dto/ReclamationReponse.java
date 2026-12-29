package ma.eniad.gestion.reclamation.web.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;

@Schema(description = "Une réclamation sur une note")
public record ReclamationReponse(
        @Schema(description = "Identifiant de la réclamation", example = "15") Long id,
        @Schema(description = "Numéro de l'étudiant", example = "123456") String etudiantNumero,
        @Schema(description = "Identifiant du PV contesté", example = "1") Long pvId,
        @Schema(description = "Code de l'élément contesté", example = "AIIR2505") String elementCode,
        @Schema(description = "Note officielle contestée, lue dans notes-service", example = "9.5",
                minimum = "0", maximum = "20") BigDecimal noteContestee,
        @Schema(description = "Motif de la réclamation, de 20 à 2000 caractères",
                example = "Je demande la vérification de ma note de recherche opérationnelle.") String motif,
        @Schema(description = "Pièce jointe éventuelle (document-service)", nullable = true,
                example = "0c5d7e2a-1b3f-4a6c-8d9e-4f5a6b7c8d90") UUID pieceJointeDocumentId,
        @Schema(description = "Statut : DEPOSEE, EN_COURS, ACCEPTEE ou REJETEE", example = "DEPOSEE") Statut statut,
        @Schema(description = "Matricule de l'enseignant destinataire", example = "ens042") String enseignantMatricule,
        @Schema(description = "Réponse motivée de l'enseignant", nullable = true,
                example = "Erreur de report, la note corrigée est 12.") String reponse,
        @Schema(description = "Nouvelle note si la réclamation est acceptée", nullable = true, example = "12.0",
                minimum = "0", maximum = "20") BigDecimal nouvelleNote,
        @Schema(description = "Date de dépôt", example = "2026-12-21T09:05:00Z") Instant dateDepot,
        @Schema(description = "Date limite de réponse de l'enseignant", example = "2026-12-26T09:05:00Z")
                Instant dateLimiteReponse,
        @Schema(description = "Date de la décision", nullable = true, example = "2026-12-22T15:30:00Z")
                Instant dateDecision) {

    public static ReclamationReponse from(Reclamation r) {
        return new ReclamationReponse(r.getId(), r.getEtudiantNumero(), r.getPvId(),
                r.getElementCode(), r.getNoteContestee(), r.getMotif(), r.getPieceJointeDocumentId(),
                r.getStatut(), r.getEnseignantMatricule(), r.getReponse(), r.getNouvelleNote(),
                r.getDateDepot(), r.getDateLimiteReponse(), r.getDateDecision());
    }
}