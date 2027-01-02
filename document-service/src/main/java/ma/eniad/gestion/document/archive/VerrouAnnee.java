package ma.eniad.gestion.document.archive;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

// À appeler avant toute création de document (PV, pièce jointe, export, relevé).
@Component
public class VerrouAnnee {

    private final ClotureAnneeRepository clotures;

    public VerrouAnnee(ClotureAnneeRepository clotures) {
        this.clotures = clotures;
    }

    public void verifierOuverte(String annee) {
        if (clotures.existsById(annee)) {
            throw new ArchiveException(HttpStatus.CONFLICT, "ANNEE_CLOTUREE",
                    "L'année " + annee + " est clôturée : lecture seule.");
        }
    }
}
