package ma.eniad.gestion.document.archive;

import java.util.regex.Pattern;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArchiveService {

    private static final Pattern ANNEE = Pattern.compile("(\\d{4})-(\\d{4})");

    private final ClotureAnneeRepository clotures;
    private final NotesPvClient notes;
    private final ApplicationEventPublisher evenements;

    public ArchiveService(ClotureAnneeRepository clotures, NotesPvClient notes,
                          ApplicationEventPublisher evenements) {
        this.clotures = clotures;
        this.notes = notes;
        this.evenements = evenements;
    }

    @Transactional
    public ClotureAnnee cloturer(String annee, String auteur) {
        verifierFormat(annee);
        if (clotures.existsById(annee)) {
            throw conflit("ANNEE_DEJA_CLOTUREE", "L'année " + annee + " est déjà clôturée.");
        }
        var pv = notes.pvDeLAnnee(annee);
        if (pv.isEmpty()) {
            throw conflit("AUCUN_PV", "Aucun PV pour l'année " + annee + ".");
        }
        if (pv.stream().anyMatch(p -> !p.definitif())) {
            throw conflit("PV_NON_DEFINITIF",
                    "Au moins un PV de l'année " + annee + " n'est pas définitif.");
        }
        int nombre = clotures.archiverDocuments(annee);
        var cloture = clotures.saveAndFlush(new ClotureAnnee(annee, auteur, nombre));
        // La publication Kafka sera un @TransactionalEventListener (après le commit).
        evenements.publishEvent(new AnneeClotureeEvent(annee, auteur));
        return cloture;
    }

    private void verifierFormat(String annee) {
        var m = ANNEE.matcher(annee);
        if (!m.matches() || Integer.parseInt(m.group(2)) != Integer.parseInt(m.group(1)) + 1) {
            throw new ArchiveException(HttpStatus.BAD_REQUEST, "ANNEE_INVALIDE",
                    "Format attendu : 2025-2026.");
        }
    }

    private ArchiveException conflit(String code, String detail) {
        return new ArchiveException(HttpStatus.CONFLICT, code, detail);
    }
}
