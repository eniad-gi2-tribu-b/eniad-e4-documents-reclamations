package ma.eniad.gestion.reclamation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import ma.eniad.gestion.reclamation.domain.Statut;
import ma.eniad.gestion.reclamation.service.ReclamationConsultationService;
import ma.eniad.gestion.reclamation.web.dto.FenetreReponse;
import ma.eniad.gestion.reclamation.web.dto.PageReponse;
import ma.eniad.gestion.reclamation.web.dto.ReclamationDetailReponse;
import ma.eniad.gestion.reclamation.web.dto.ReclamationReponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de lecture des réclamations. Les écritures sont dans un autre contrôleur. */
@RestController
@RequestMapping("/api/reclamations")
@Tag(name = "Réclamations")
public class ReclamationConsultationController {

    private final ReclamationConsultationService service;

    public ReclamationConsultationController(ReclamationConsultationService service) {
        this.service = service;
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @GetMapping("/moi")
    @Operation(summary = "Mes réclamations",
            description = "Rôle : ETUDIANT. Filtrage par numero_etudiant du jeton.")
    @ApiResponse(responseCode = "403", description = "L'appelant n'est pas un étudiant")
    public PageReponse<ReclamationReponse> mesReclamations(
            @PageableDefault(size = 20, sort = "dateDepot", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.mesReclamations(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une réclamation et son historique",
            description = "Rôles : l'étudiant concerné, l'enseignant destinataire, le personnel.")
    @ApiResponse(responseCode = "403", description = "Accès à une réclamation qui n'est pas la sienne")
    @ApiResponse(responseCode = "404", description = "Réclamation introuvable")
    public ReclamationDetailReponse detail(@PathVariable Long id) {
        return service.detail(id);
    }

    @PreAuthorize("hasAnyRole('ENSEIGNANT','SCOLARITE','DIRECTION')")
    @GetMapping
    @Operation(summary = "Lister les réclamations",
            description = "Rôles : ENSEIGNANT (ses éléments), SCOLARITE, DIRECTION. "
                    + "enRetard=true ne garde que les réclamations sans réponse après la date limite.")
    @ApiResponse(responseCode = "403", description = "Rôle insuffisant")
    public PageReponse<ReclamationReponse> lister(
            @Parameter(description = "Identifiant du PV") @RequestParam(required = false) Long pvId,
            @Parameter(description = "DEPOSEE, EN_COURS, ACCEPTEE ou REJETEE") @RequestParam(required = false) Statut statut,
            @Parameter(description = "Code de l'élément, par exemple AIIR2505") @RequestParam(required = false) String elementCode,
            @RequestParam(required = false) Boolean enRetard,
            @PageableDefault(size = 20, sort = "dateDepot", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.lister(pvId, statut, elementCode, enRetard, pageable);
    }

    @GetMapping("/fenetres/{pvId}")
    @Operation(summary = "Fenêtre de dépôt d'un PV",
            description = "Tout utilisateur authentifié. Dates d'ouverture et de limite du dépôt, statut du PV.")
    @ApiResponse(responseCode = "404", description = "Aucune fenêtre pour ce PV")
    public FenetreReponse fenetre(@PathVariable Long pvId) {
        return service.fenetre(pvId);
    }
}