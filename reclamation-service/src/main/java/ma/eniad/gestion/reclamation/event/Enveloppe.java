package ma.eniad.gestion.reclamation.event;

import java.time.Instant;
import java.util.UUID;

public record Enveloppe<T>(String eventId, String type, int version,
                           Instant occurredAt, String source, T payload) {

    public static final String SOURCE = "reclamation-service";

    public static <T> Enveloppe<T> de(String type, T payload) {
        return new Enveloppe<>(UUID.randomUUID().toString(), type, 1, Instant.now(), SOURCE, payload);
    }
}