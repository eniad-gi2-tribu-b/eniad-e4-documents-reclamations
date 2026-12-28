package ma.eniad.gestion.reclamation.web.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/** Format de page des conventions : content, totalElements, totalPages, number, size. */
public record PageReponse<T>(List<T> content, long totalElements, int totalPages, int number, int size) {

    public static <T> PageReponse<T> de(Page<T> page) {
        return new PageReponse<>(page.getContent(), page.getTotalElements(), page.getTotalPages(),
                page.getNumber(), page.getSize());
    }
}