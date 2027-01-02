package ma.eniad.gestion.document.archive;

import java.util.List;

public record PageArchives(
        List<DocumentArchive> content,
        long totalElements,
        int totalPages,
        int number,
        int size) {
}
