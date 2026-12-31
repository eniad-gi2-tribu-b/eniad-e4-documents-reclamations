package ma.eniad.gestion.document.client;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * Transmet à notes-service le jeton de l'utilisateur qui a fait la requête.
 * Utilisé seulement par NotesFeignApi, pour ne pas envoyer le jeton ailleurs.
 * À remplacer par IntercepteurFeign si le projet adopte le module commons.
 */
class JetonInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requete) {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken jeton) {
            requete.header(HttpHeaders.AUTHORIZATION, "Bearer " + jeton.getToken().getTokenValue());
        }
    }
}
