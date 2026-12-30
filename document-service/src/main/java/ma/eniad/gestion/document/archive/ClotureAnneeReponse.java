package ma.eniad.gestion.document.archive;

import java.time.Instant;

public record ClotureAnneeReponse(String anneeUniversitaire, Instant dateCloture,
                                  String clotureePar, int nombreDocuments) {

    static ClotureAnneeReponse depuis(ClotureAnnee c) {
        return new ClotureAnneeReponse(c.getAnneeUniversitaire(), c.getDateCloture(),
                c.getClotureePar(), c.getNombreDocuments());
    }
}
