package ma.eniad.gestion.reclamation.config;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "eniad.securite.mode", havingValue = "jwt")
public class UtilisateurCourantJwt implements UtilisateurCourant {

    @Override
    public Optional<String> numeroEtudiant() {
        return claim("numero_etudiant");
    }

    @Override
    public Optional<String> matricule() {
        return claim("matricule");
    }

    @Override
    public Optional<String> filiere() {
        return claim("filiere");
    }

    @Override
    public Set<String> roles() {
        return jeton().map(j -> j.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .collect(Collectors.toSet()))
            .orElse(Set.of());
    }

    private Optional<String> claim(String nom) {
        return jeton().map(j -> j.getToken().getClaimAsString(nom));
    }

    private Optional<JwtAuthenticationToken> jeton() {
        return SecurityContextHolder.getContext().getAuthentication()
                instanceof JwtAuthenticationToken j ? Optional.of(j) : Optional.empty();
    }
}