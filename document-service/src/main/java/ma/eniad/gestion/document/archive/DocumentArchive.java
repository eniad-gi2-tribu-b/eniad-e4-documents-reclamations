package ma.eniad.gestion.document.archive;

import java.time.Instant;
import java.util.UUID;

// Mêmes champs que le schéma Document du contrat.
public record DocumentArchive(
        UUID id,
        String type,
        String anneeUniversitaire,
        Long pvId,
        String etudiantNumero,
        int version,
        String nomFichier,
        String typeMime,
        long tailleOctets,
        String sha256,
        String cleStockage,
        Instant dateGeneration,
        String generePar,
        boolean archive) {
}
