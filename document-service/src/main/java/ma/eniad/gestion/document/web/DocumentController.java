package ma.eniad.gestion.document.web;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import ma.eniad.gestion.document.entity.DocumentEntity;
import ma.eniad.gestion.document.messaging.PvGenereEvent;
import ma.eniad.gestion.document.messaging.PvGenereProducer;
import ma.eniad.gestion.document.repository.DocumentRepository;
import ma.eniad.gestion.document.security.PvAccessGuard;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final StorageService storageService;
    private final PvGenereProducer pvGenereProducer;
    private final PvAccessGuard pvAccessGuard;
    private final DocumentRepository documentRepository;

    public DocumentController(
            StorageService storageService,
            PvGenereProducer pvGenereProducer,
            PvAccessGuard pvAccessGuard,
            DocumentRepository documentRepository
    ) {
        this.storageService = storageService;
        this.pvGenereProducer = pvGenereProducer;
        this.pvAccessGuard = pvAccessGuard;
        this.documentRepository = documentRepository;
    }

    @PostMapping("/pv/generer")
    public ResponseEntity<Void> genererPv(
            @RequestParam Long pvId,
            @RequestParam(defaultValue = "2026-2027") String anneeUniversitaire,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) throws IOException {
        pvAccessGuard.checkPvAccess(userRole);

        byte[] pdfBytes = new byte[0];
        String cleStockage = "pv/pv-" + pvId + ".pdf";

        String storedKey = storageService.storePdf(cleStockage, pdfBytes);

        DocumentEntity saved = sauvegarderMetadataPv(
                pvId, storedKey, pdfBytes, userRole, anneeUniversitaire
        );

        pvGenereProducer.publish(
                new PvGenereEvent(saved.getId(), storedKey, saved.getVersion(), Instant.now())
        );

        return ResponseEntity.accepted().build();
    }

    @GetMapping
    public ResponseEntity<List<DocumentEntity>> listerDocuments() {
        return ResponseEntity.ok(documentRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentEntity> getDocumentById(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) {
        DocumentEntity doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable"));

        if ("PV".equalsIgnoreCase(doc.getType())) {
            pvAccessGuard.checkPvAccess(userRole);
        }
        return ResponseEntity.ok(doc);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) throws IOException {
        DocumentEntity doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable"));

        if ("PV".equalsIgnoreCase(doc.getType())) {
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

    private DocumentEntity sauvegarderMetadataPv(
            Long pvId,
            String cleStockage,
            byte[] pdfBytes,
            String generePar,
            String anneeUniversitaire
    ) {
        DocumentEntity doc = new DocumentEntity();
        doc.setType("PV");
        doc.setTypeMime("application/pdf");
        doc.setPvId(pvId);
        doc.setNomFichier("pv-" + pvId + ".pdf");
        doc.setCleStockage(cleStockage);
        doc.setTailleOctets((long) pdfBytes.length);
        doc.setSha256(sha256Hex(pdfBytes));
        doc.setGenerePar(generePar);
        doc.setAnneeUniversitaire(anneeUniversitaire);
        doc.setVersion(1);
        doc.setDateGeneration(Instant.now());
        doc.setArchive(false);
        return documentRepository.save(doc);
    }

    private String sha256Hex(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}