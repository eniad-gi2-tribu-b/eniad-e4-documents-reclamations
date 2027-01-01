package ma.eniad.gestion.document.web;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import ma.eniad.gestion.document.domain.Document;
import ma.eniad.gestion.document.messaging.PvGenereEvent;
import ma.eniad.gestion.document.messaging.PvGenereProducer;
import ma.eniad.gestion.document.repository.DocumentRepository;
import ma.eniad.gestion.document.security.PvAccessGuard;
import ma.eniad.gestion.document.service.PvPreparationService;
import ma.eniad.gestion.document.service.PvPret;
import ma.eniad.gestion.document.storage.StorageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final StorageService storageService;
    private final PvGenereProducer pvGenereProducer;
    private final PvAccessGuard pvAccessGuard;
    private final DocumentRepository documentRepository;
    private final PvPreparationService pvPreparationService;

    public DocumentController(
            StorageService storageService,
            PvGenereProducer pvGenereProducer,
            PvAccessGuard pvAccessGuard,
            DocumentRepository documentRepository,
            PvPreparationService pvPreparationService
    ) {
        this.storageService = storageService;
        this.pvGenereProducer = pvGenereProducer;
        this.pvAccessGuard = pvAccessGuard;
        this.documentRepository = documentRepository;
        this.pvPreparationService = pvPreparationService;
    }

    @PostMapping("/pv/{pvId}")
    public ResponseEntity<Void> genererPv(
            @PathVariable Long pvId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestHeader(value = "X-User-Id", required = false) String userId
    ) throws IOException {
        pvAccessGuard.checkPvAccess(userRole);

        String utilisateur = (userId != null && !userId.isBlank()) ? userId : userRole;

        PvPret pret = pvPreparationService.preparer(pvId, utilisateur);

        Document doc = pret.document();
        Document saved = documentRepository.saveAndFlush(doc);

        String storedKey = storageService.storePdf(saved.getCleStockage(), pret.contenu());

        pvGenereProducer.publish(
                new PvGenereEvent(saved.getId(), storedKey, saved.getVersion(), Instant.now())
        );

        return ResponseEntity.accepted().build();
    }

    @GetMapping
    public ResponseEntity<List<Document>> listerDocuments() {
        return ResponseEntity.ok(documentRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocumentById(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable"));

        if (pvAccessGuard.isPvType(doc.getType())) {
            pvAccessGuard.checkPvAccess(userRole);
        }
        return ResponseEntity.ok(doc);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) throws IOException {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable"));

        if (pvAccessGuard.isPvType(doc.getType())) {
            pvAccessGuard.checkPvAccess(userRole);
        }

        byte[] content = storageService.loadPdf(doc.getCleStockage());
        String filename = (doc.getNomFichier() != null && !doc.getNomFichier().isBlank())
                ? doc.getNomFichier()
                : "document-" + id + ".pdf";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(content);
    }
}