package ma.eniad.gestion.document.archive;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/archives")
public class ArchiveController {

    private final ArchiveService service;

    private final ArchiveConsultationService consultation;

    public ArchiveController(ArchiveService service, ArchiveConsultationService consultation) {
        this.service = service;
        this.consultation = consultation;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTION', 'SCOLARITE', 'PERSONNEL', 'ADMIN')")
    public PageArchives consulter(@RequestParam(name = "annee", required = false) String annee,
                                  @RequestParam(name = "type", required = false) String type,
                                  @RequestParam(name = "page", defaultValue = "0") int page,
                                  @RequestParam(name = "size", defaultValue = "20") int size) {
        return consultation.consulter(annee, type, page, size);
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
