package ma.eniad.gestion.reclamation.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import org.springframework.data.domain.Page;

/** Format de page des conventions : content, totalElements, totalPages, number, size. */
@Schema(description = "Page de résultats")
public record PageReponse<T>(
        @Schema(description = "Éléments de la page") List<T> content,
        @Schema(description = "Nombre total d'éléments", example = "1") long totalElements,
        @Schema(description = "Nombre total de pages", example = "1") int totalPages,
        @Schema(description = "Numéro de la page, à partir de 0", example = "0") int number,
        @Schema(description = "Taille de la page", example = "20") int size) {

    public static <T> PageReponse<T> de(Page<T> page) {
        return new PageReponse<>(page.getContent(), page.getTotalElements(), page.getTotalPages(),
                page.getNumber(), page.getSize());
    }
}