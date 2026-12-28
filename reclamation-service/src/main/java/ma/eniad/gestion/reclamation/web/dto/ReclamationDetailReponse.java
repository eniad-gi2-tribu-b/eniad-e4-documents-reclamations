package ma.eniad.gestion.reclamation.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import ma.eniad.gestion.reclamation.domain.HistoriqueStatut;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;

/** Une réclamation avec son historique de statuts. */
public record ReclamationDetailReponse(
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
        Instant dateDecision,
        List<ChangementStatutReponse> historique) {

    public static ReclamationDetailReponse from(Reclamation r, List<HistoriqueStatut> historique) {
        ReclamationReponse base = ReclamationReponse.from(r);
        return new ReclamationDetailReponse(base.id(), base.etudiantNumero(), base.pvId(),
                base.elementCode(), base.noteContestee(), base.motif(), base.pieceJointeDocumentId(),
                base.statut(), base.enseignantMatricule(), base.reponse(), base.nouvelleNote(),
                base.dateDepot(), base.dateLimiteReponse(), base.dateDecision(),
                historique.stream().map(ChangementStatutReponse::from).toList());
    }
}