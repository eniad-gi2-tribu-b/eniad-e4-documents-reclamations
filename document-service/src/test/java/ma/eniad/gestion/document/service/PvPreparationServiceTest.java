package ma.eniad.gestion.document.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import ma.eniad.gestion.document.client.NotesClientSimule;
import ma.eniad.gestion.document.domain.Document;
import ma.eniad.gestion.document.domain.TypeDocument;
import ma.eniad.gestion.document.pv.PvPdfGenerator;
import ma.eniad.gestion.document.repository.DocumentRepository;
import ma.eniad.gestion.document.web.error.PvIntrouvableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PvPreparationServiceTest {

    private final DocumentRepository documents = mock(DocumentRepository.class);
    private final PvPreparationService service =
            new PvPreparationService(new NotesClientSimule(), documents, new PvPdfGenerator());

    @BeforeEach
    void aucuneVersion() {
        when(documents.findFirstByTypeAndPvIdOrderByVersionDesc(any(), any())).thenReturn(Optional.empty());
    }

    private void versionExistante(TypeDocument type, Long pvId, int version) {
        Document document = new Document(type, "2025-2026", pvId, null, version, "x.pdf", "application/pdf",
                1L, "a".repeat(64), "x", Instant.now(), "scolarite01");
        when(documents.findFirstByTypeAndPvIdOrderByVersionDesc(type, pvId)).thenReturn(Optional.of(document));
    }

    @Test
    void preparePremiereVersionAuFormatDuContrat() throws Exception {
        PvPret pret = service.preparer(1L, "scolarite01");
        Document document = pret.document();

        assertThat(document.getType()).isEqualTo(TypeDocument.PV_PROVISOIRE);
        assertThat(document.getAnneeUniversitaire()).isEqualTo("2025-2026");
        assertThat(document.getPvId()).isEqualTo(1L);
        assertThat(document.getEtudiantNumero()).isNull();
        assertThat(document.getVersion()).isEqualTo(1);
        assertThat(document.getNomFichier()).isEqualTo("PV_1_v1.pdf");
        assertThat(document.getTypeMime()).isEqualTo("application/pdf");
        assertThat(document.getCleStockage()).isEqualTo("PV_PROVISOIRE/1/1.pdf");
        assertThat(document.getGenerePar()).isEqualTo("scolarite01");
        assertThat(document.getDateGeneration()).isNotNull();
        assertThat(document.isArchive()).isFalse();
        assertThat(document.getTailleOctets()).isEqualTo(pret.contenu().length);
        assertThat(document.getSha256()).isEqualTo(HexFormat.of()
                .formatHex(MessageDigest.getInstance("SHA-256").digest(pret.contenu())));
    }

    @Test
    void ajouteUnALaDerniereVersion() {
        versionExistante(TypeDocument.PV_DEFINITIF, 2L, 3);

        Document document = service.preparer(2L, "scolarite01").document();

        assertThat(document.getVersion()).isEqualTo(4);
        assertThat(document.getNomFichier()).isEqualTo("PV_2_v4.pdf");
        assertThat(document.getCleStockage()).isEqualTo("PV_DEFINITIF/2/4.pdf");
    }

    @Test
    void lesVersionsProvisoiresNeComptentPasPourLeDefinitif() {
        versionExistante(TypeDocument.PV_PROVISOIRE, 2L, 5);

        assertThat(service.preparer(2L, "scolarite01").document().getVersion()).isEqualTo(1);
    }

    @Test
    void nEnregistreRien() {
        assertThat(service.preparer(1L, "scolarite01").document().getId()).isNull();
        verify(documents, never()).save(any());
    }

    @Test
    void pvInconnuRemonteLErreur() {
        assertThatThrownBy(() -> service.preparer(99L, "scolarite01")).isInstanceOf(PvIntrouvableException.class);
    }
}
