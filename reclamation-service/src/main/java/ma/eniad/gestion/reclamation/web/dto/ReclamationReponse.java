package ma.eniad.gestion.reclamation.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;

public record ReclamationReponse(
        Long id,
        String etudiantNumero,
        Long pvId,
        String elementCode,
        BigDecimal noteContestee,
        String motif,
        UUID pieceJointeDocumentId,
        Statut statut,
        String enseignantMatricule,
        String reponse,
        BigDecimal nouvelleNote,
        Instant dateDepot,
        Instant dateLimiteReponse,
        Instant dateDecision) {

    public static ReclamationReponse from(Reclamation r) {
        return new ReclamationReponse(r.getId(), r.getEtudiantNumero(), r.getPvId(),
                r.getElementCode(), r.getNoteContestee(), r.getMotif(), r.getPieceJointeDocumentId(),
                r.getStatut(), r.getEnseignantMatricule(), r.getReponse(), r.getNouvelleNote(),
                r.getDateDepot(), r.getDateLimiteReponse(), r.getDateDecision());
    }
}