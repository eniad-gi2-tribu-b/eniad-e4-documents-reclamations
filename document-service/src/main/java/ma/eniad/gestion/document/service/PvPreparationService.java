package ma.eniad.gestion.document.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import ma.eniad.gestion.document.client.NotesClient;
import ma.eniad.gestion.document.domain.Document;
import ma.eniad.gestion.document.domain.TypeDocument;
import ma.eniad.gestion.document.pv.PvData;
import ma.eniad.gestion.document.pv.PvPdfGenerator;
import ma.eniad.gestion.document.pv.StatutPv;
import ma.eniad.gestion.document.repository.DocumentRepository;
import org.springframework.stereotype.Service;

/**
 * Prépare un PV : lecture dans notes-service, numéro de version, PDF et métadonnées.
 * N'enregistre rien : l'appelant stocke le fichier puis enregistre le Document.
 */
@Service
public class PvPreparationService {

    private final NotesClient notes;
    private final DocumentRepository documents;
    private final PvPdfGenerator pdf;

    public PvPreparationService(NotesClient notes, DocumentRepository documents, PvPdfGenerator pdf) {
        this.notes = notes;
        this.documents = documents;
        this.pdf = pdf;
    }

    /** @param generePar identifiant de l'utilisateur qui demande le PV */
    public PvPret preparer(Long pvId, String generePar) {
        PvData pv = notes.deliberation(pvId);
        TypeDocument type = pv.statut() == StatutPv.DEFINITIF
                ? TypeDocument.PV_DEFINITIF : TypeDocument.PV_PROVISOIRE;
        int version = documents.findFirstByTypeAndPvIdOrderByVersionDesc(type, pvId)
                .map(Document::getVersion).orElse(0) + 1;
        byte[] contenu = pdf.generer(pv);

        // Formats du contrat : PV_1_v1.pdf et PV_PROVISOIRE/1/1.pdf
        String nomFichier = "PV_" + pvId + "_v" + version + ".pdf";
        String cleStockage = type + "/" + pvId + "/" + version + ".pdf";
        Document document = new Document(type, pv.anneeUniversitaire(), pvId, null, version, nomFichier,
                "application/pdf", contenu.length, sha256(contenu), cleStockage, Instant.now(), generePar);
        return new PvPret(contenu, document);
    }

    private static String sha256(byte[] contenu) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(contenu));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 absent de la JVM", e);
        }
    }
}
