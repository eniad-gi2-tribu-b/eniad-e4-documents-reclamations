package ma.eniad.gestion.reclamation.client;

import java.util.Map;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Version SIMULÉE : données de test, à remplacer par l'appel réel au service Référentiel. */
@Component
@ConditionalOnProperty(name = "eniad.clients.mode", havingValue = "simule", matchIfMissing = true)
public class ReferentielClientSimule implements ReferentielClient {

    private static final Map<String, String> RESPONSABLES = Map.of(
            "AIIR2505", "ens042",
            "AIIR2105", "ens042");

    @Override
    public Optional<String> enseignantResponsable(String elementCode) {
        return Optional.ofNullable(RESPONSABLES.get(elementCode));
    }
}