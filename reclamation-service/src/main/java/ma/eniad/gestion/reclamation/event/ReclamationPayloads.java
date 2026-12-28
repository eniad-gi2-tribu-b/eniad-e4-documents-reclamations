package ma.eniad.gestion.reclamation.event;

import java.math.BigDecimal;

public final class ReclamationPayloads {

    private ReclamationPayloads() {
    }

    public record Deposee(Long reclamationId, String numero, Long pvId,
                          String elementCode, String enseignantMatricule) {
    }

    public record Acceptee(Long reclamationId, String numero, Long pvId, String elementCode,
                           BigDecimal nouvelleNote, String enseignantMatricule, String reponse) {
    }

    public record Rejetee(Long reclamationId, String numero, Long pvId,
                          String elementCode, String reponse) {
    }
}