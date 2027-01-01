package ma.eniad.gestion.reclamation.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity // Active @PreAuthorize et @Secured
public class SecurityConfig {

    @Bean
    SecurityFilterChain filtres(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                // Endpoints publics (santé + Swagger)
                .requestMatchers("/actuator/health", "/swagger-ui.html",
                        "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // Tout le reste nécessite un jeton valide
                .anyRequest().authenticated()
            )
            // Active la validation des JWT via Keycloak
            .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()));
        
        return http.build();
    }

    @Bean
    JwtAuthenticationConverter convertisseur() {
        JwtAuthenticationConverter c = new JwtAuthenticationConverter();
        // Extrait les rôles du champ "realm_access.roles" de Keycloak
        c.setJwtGrantedAuthoritiesConverter(SecurityConfig::roles);
        return c;
    }

    private static List<GrantedAuthority> roles(Jwt jwt) {
        Map<String, Object> acces = jwt.getClaimAsMap("realm_access");
        if (acces == null || !(acces.get("roles") instanceof List<?> liste)) {
            return List.of();
        }
        return liste.stream()
                .map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r))
                .toList();
    }
}