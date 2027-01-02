package ma.eniad.gestion.reclamation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import ma.eniad.gestion.reclamation.service.ReclamationService;
import ma.eniad.gestion.reclamation.web.dto.DecisionRequete;
import ma.eniad.gestion.reclamation.web.dto.ReclamationCreation;
import ma.eniad.gestion.reclamation.web.dto.ReclamationReponse;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reclamations")
@Tag(name = "Réclamations")
public class ReclamationEcritureController {

    private final ReclamationService service;

    public ReclamationEcritureController(ReclamationService service) {
        this.service = service;
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @PostMapping
    @Operation(summary = "Déposer une réclamation",
            description = "Rôle : ETUDIANT. La note contestée est lue dans notes-service, jamais saisie. "
                    + "Dépôt possible seulement si le PV est publié en provisoire et avant la date limite. "
                    + "Une seule réclamation par élément et par PV. Motif de 20 à 2 000 caractères.")
    @ApiResponse(responseCode = "201", description = "Réclamation déposée",
            headers = @Header(name = "Location", description = "URL de la réclamation créée",
                    schema = @Schema(type = "string", example = "/api/reclamations/15")))
    @ApiResponse(responseCode = "400", description = "Champs invalides (VALIDATION_ERREUR, CORPS_ILLISIBLE)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide")
    @ApiResponse(responseCode = "403", description = "Rôle ETUDIANT requis (ACCES_REFUSE)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409",
            description = "Hors délai (RECLAMATION_HORS_DELAI) ou réclamation déjà déposée pour cet élément (RECLAMATION_DEJA_DEPOSEE)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<ReclamationReponse> deposer(@Valid @RequestBody ReclamationCreation demande) {
        ReclamationReponse creee = service.deposer(demande);
        return ResponseEntity.created(URI.create("/api/reclamations/" + creee.id())).body(creee);
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @PatchMapping("/{id}/prise-en-charge")
    @Operation(summary = "Passer en EN_COURS",
            description = "Rôle : ENSEIGNANT destinataire. L'enseignant passe la réclamation en EN_COURS en l'ouvrant.")
    @ApiResponse(responseCode = "200", description = "Réclamation en cours")
    @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide")
    @ApiResponse(responseCode = "403", description = "Enseignant non destinataire (ACCES_REFUSE)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Réclamation introuvable (RECLAMATION_INTROUVABLE)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Transition impossible depuis le statut actuel",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public ReclamationReponse prendreEnCharge(
            @Parameter(description = "Identifiant de la réclamation", example = "15") @PathVariable Long id) {
        return service.prendreEnCharge(id);
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @PostMapping("/{id}/decision")
    @Operation(summary = "Accepter ou rejeter",
            description = "Rôle : ENSEIGNANT destinataire. Accepter exige une nouvelle note entre 0 et 20, différente "
                    + "de l'ancienne, et une réponse. Rejeter exige une réponse d'au moins 20 caractères. "
                    + "Une décision est définitive. Publie ReclamationAcceptee ou ReclamationRejetee.")
    @ApiResponse(responseCode = "200", description = "Décision enregistrée")
    @ApiResponse(responseCode = "400", description = "Décision invalide (note hors bornes, réponse manquante ou trop courte)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide")
    @ApiResponse(responseCode = "403", description = "Enseignant non destinataire (ACCES_REFUSE)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Réclamation introuvable (RECLAMATION_INTROUVABLE)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Décision déjà prise ou transition impossible",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public ReclamationReponse decider(
            @Parameter(description = "Identifiant de la réclamation", example = "15") @PathVariable Long id,
            @Valid @RequestBody DecisionRequete demande) {
        return service.decider(id, demande);
    }
}