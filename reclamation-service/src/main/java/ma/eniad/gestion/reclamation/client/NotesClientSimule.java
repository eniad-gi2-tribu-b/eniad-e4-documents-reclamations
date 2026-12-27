package ma.eniad.gestion.reclamation.client;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Version SIMULÉE : données de test, à remplacer par l'appel réel au service Notes. */
@Component
@ConditionalOnProperty(name = "eniad.clients.mode", havingValue = "simule", matchIfMissing = true)
public class NotesClientSimule implements NotesClient {

    private record Cle(String etudiantNumero, Long pvId, String elementCode) { }

    private static final Map<Cle, BigDecimal> NOTES = Map.of(
            new Cle("123456", 1L, "AIIR2505"), new BigDecimal("9.50"),
            new Cle("123456", 1L, "AIIR2105"), new BigDecimal("9.50"),
            new Cle("654321", 1L, "AIIR2505"), new BigDecimal("9.50"));

    @Override
    public Optional<BigDecimal> noteDe(String etudiantNumero, Long pvId, String elementCode) {
        return Optional.ofNullable(NOTES.get(new Cle(etudiantNumero, pvId, elementCode)));
    }
}