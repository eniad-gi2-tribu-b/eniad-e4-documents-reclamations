package ma.eniad.gestion.document.messaging;

import java.time.Instant;
import java.util.UUID;

public record PvGenereEvent(
        UUID documentId,
        String storageKey,
        int version,
        Instant occurredAt
) {}