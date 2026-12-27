package ma.eniad.gestion.document.security;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PvAccessGuard {

    private static final Set<String> PERSONNEL_ROLES = Set.of(
            "ROLE_PERSONNEL", "PERSONNEL", "ROLE_ADMIN", "ADMIN", "ROLE_SCOLARITE", "SCOLARITE"
    );

    public void checkPvAccess(String roleHeader) {
        if (roleHeader == null || roleHeader.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès PV réservé au personnel");
        }
        String normalized = roleHeader.trim().toUpperCase();
        if (!PERSONNEL_ROLES.contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès PV réservé au personnel");
        }
    }
}