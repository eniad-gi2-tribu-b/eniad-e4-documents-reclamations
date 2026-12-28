package ma.eniad.gestion.reclamation.web.dto;

import java.time.Instant;
import ma.eniad.gestion.reclamation.domain.FenetreReclamation;

public record FenetreReponse(
        Long pvId,
        String anneeUniversitaire,
        String semestreCode,
        Instant dateOuverture,
        Instant dateLimite,
        String statutPv) {

    public static FenetreReponse from(FenetreReclamation f) {
        return new FenetreReponse(f.getPvId(), f.getAnneeUniversitaire(), f.getSemestreCode(),
                f.getDateOuverture(), f.getDateLimite(), f.getStatutPv());
    }
}