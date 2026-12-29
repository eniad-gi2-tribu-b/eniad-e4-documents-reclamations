package ma.eniad.gestion.reclamation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.eniad.gestion.reclamation.service.ReclamationService;
import ma.eniad.gestion.reclamation.web.dto.DecisionRequete;
import ma.eniad.gestion.reclamation.web.dto.ReclamationCreation;
import ma.eniad.gestion.reclamation.web.dto.ReclamationReponse;
import java.net.URI;
import org.springframework.http.ResponseEntity;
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

    @PostMapping
    @Operation(summary = "Déposer une réclamation", description = "Rôle : ETUDIANT.")
    public ResponseEntity<ReclamationReponse> deposer(@Valid @RequestBody ReclamationCreation demande) {
        ReclamationReponse creee = service.deposer(demande);
        return ResponseEntity.created(URI.create("/api/reclamations/" + creee.id())).body(creee);
    }

    @PatchMapping("/{id}/prise-en-charge")
    @Operation(summary = "Prendre en charge", description = "Enseignant destinataire.")
    public ReclamationReponse prendreEnCharge(@PathVariable Long id) {
        return service.prendreEnCharge(id);
    }

    @PostMapping("/{id}/decision")
    @Operation(summary = "Accepter ou rejeter", description = "Enseignant destinataire.")
    public ReclamationReponse decider(@PathVariable Long id, @Valid @RequestBody DecisionRequete demande) {
        return service.decider(id, demande);
    }
}
