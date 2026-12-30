package ma.eniad.gestion.document.archive;

import java.util.List;
import org.springframework.stereotype.Component;

// Données simulées, à remplacer par un client Feign quand notes-service exposera la liste des PV.
@Component
public class NotesPvClientSimule implements NotesPvClient {

    @Override
    public List<PvStatut> pvDeLAnnee(String annee) {
        return switch (annee) {
            case "2025-2026" -> List.of(new PvStatut(1, true), new PvStatut(2, true));
            case "2026-2027" -> List.of(new PvStatut(3, true), new PvStatut(4, false));
            default -> List.of();
        };
    }
}
