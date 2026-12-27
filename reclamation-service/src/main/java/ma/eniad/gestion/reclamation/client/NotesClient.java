package ma.eniad.gestion.reclamation.client;

import java.math.BigDecimal;
import java.util.Optional;


public interface NotesClient {

    Optional<BigDecimal> noteDe(String etudiantNumero, Long pvId, String elementCode);
}