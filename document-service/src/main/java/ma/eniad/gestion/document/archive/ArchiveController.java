package ma.eniad.gestion.document.archive;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/archives")
public class ArchiveController {

    private final ArchiveService service;

    public ArchiveController(ArchiveService service) {
        this.service = service;
    }

    @PostMapping("/{annee}/cloture")
    @PreAuthorize("hasRole('DIRECTION')")
    public ClotureAnneeReponse cloturer(@PathVariable("annee") String annee,
                                        @AuthenticationPrincipal Jwt jwt) {
        String auteur = jwt.getClaimAsString("preferred_username");
        return ClotureAnneeReponse.depuis(
                service.cloturer(annee, auteur != null ? auteur : jwt.getSubject()));
    }
}
