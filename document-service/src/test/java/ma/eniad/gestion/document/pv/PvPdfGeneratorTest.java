package ma.eniad.gestion.document.pv;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.IntStream;
import ma.eniad.gestion.document.client.NotesClientSimule;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

class PvPdfGeneratorTest {

    private final PvPdfGenerator generateur = new PvPdfGenerator();

    private static PvData pv(StatutPv statut, List<LignePv> lignes) {
        return new PvData(1L, null, statut, "2025-2026", null, null, null, null, null,
                List.of(), lignes, List.of());
    }

    private static LignePv ligne(String numero, String nom, BigDecimal moyenne) {
        return new LignePv(numero, nom, "Zoé", moyenne, "VALIDE", null, List.of());
    }

    private String texte(PvData pv) throws IOException {
        try (PDDocument document = PDDocument.load(generateur.generer(pv))) {
            return new PDFTextStripper().getText(document);
        }
    }

    @Test
    void produitUnPdf() {
        byte[] pdf = generateur.generer(new NotesClientSimule().deliberation(1L));
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }

    @Test
    void gardeLesAccents() throws IOException {
        assertThat(texte(new NotesClientSimule().deliberation(2L)))
                .contains("Procès-verbal de délibération", "PV DÉFINITIF", "GI (données simulées)", "24/06/2026",
                        "AIIR2505 RECH OPER",
                        "GARÇON", "OUÉDRAOGO", "Loïc", "Maëlle", "Non validé");
    }

    @Test
    void utilisePlusieursPagesSansPerdreDEtudiant() throws IOException {
        List<LignePv> lignes = IntStream.range(0, 150)
                .mapToObj(i -> ligne("N" + (1000 + i), "NOM", BigDecimal.TEN)).toList();
        byte[] pdf = generateur.generer(pv(StatutPv.PROVISOIRE, lignes));

        try (PDDocument document = PDDocument.load(pdf)) {
            int pages = document.getNumberOfPages();
            assertThat(pages).isGreaterThan(2);
            assertThat(new PDFTextStripper().getText(document)).contains(lignes.stream().map(LignePv::numero).toList());
            for (int page = 1; page <= pages; page++) {
                PDFTextStripper extracteur = new PDFTextStripper();
                extracteur.setStartPage(page);
                extracteur.setEndPage(page);
                assertThat(extracteur.getText(document)).contains("Résultat", "page " + page + " / " + pages);
            }
        }
    }

    @Test
    void accepteLesValeursAbsentesEtUnPvSansEtudiant() throws IOException {
        assertThat(texte(pv(StatutPv.PROVISOIRE, List.of()))).contains("PV PROVISOIRE", "Nombre d'étudiants : 0");
        assertThat(texte(pv(StatutPv.PROVISOIRE, List.of(new LignePv(null, null, null, null, null, null, List.of())))))
                .contains("Nombre d'étudiants : 1");
    }

    @Test
    void neTronquePasUnNomTropLong() throws IOException {
        String nom = "ABCDEFGHIJ".repeat(6);
        String texte = texte(pv(StatutPv.PROVISOIRE, List.of(ligne("1", nom, BigDecimal.TEN))));
        assertThat(texte.replaceAll("[^A-J]", "")).hasSizeGreaterThanOrEqualTo(60);
        assertThat(texte(pv(StatutPv.PROVISOIRE, List.of(ligne("1", "EL " + "FASSI ".repeat(12), BigDecimal.TEN))))
                .split("FASSI", -1)).hasSize(13);
    }

    @Test
    void afficheLesNotesParElement() throws IOException {
        LignePv ligne = new LignePv("200101", "Nom", "Prenom", new BigDecimal("11.38"), "Admis (texte libre)", "Passable", List.of(
                new NoteElement("AIIR2105", new BigDecimal("13.00"), "VALIDE", BigDecimal.ZERO),
                new NoteElement("AIIR2505", new BigDecimal("7.00"), "COMPENSE", new BigDecimal("0.5")),
                new NoteElement("AIIR2605", null, "CODE_INCONNU", null)));

        // Un texte trop long pour sa colonne passe à la ligne : on compare sans les retours.
        assertThat(texte(pv(StatutPv.PROVISOIRE, List.of(ligne))).replaceAll("\\s+", " "))
                .contains("11,38", "Admis (texte libre)", "Passable", "AIIR2105 : 13,00 Validé", "AIIR2505 : 7,00 Compensé (jury : 0,50)",
                        "AIIR2605 : - CODE_INCONNU");
    }

    @Test
    void afficheLesDecisionsDuJury() throws IOException {
        PvData pv = new PvData(1L, "42", StatutPv.DEFINITIF, "2025-2026", null, null, null, null, null, List.of(),
                List.of(), List.of(new DecisionJury("123477", "AIIR2505", "VALIDE_PAR_JURY", BigDecimal.ONE, "Rachat")));

        assertThat(texte(pv)).contains("PV n° 42", "Décisions du jury", "123477", "Validé par le jury", "1,00", "Rachat");
    }

    @Test
    void nEcritPasLesInformationsAbsentes() throws IOException {
        assertThat(texte(pv(StatutPv.PROVISOIRE, List.of())))
                .contains("PV n° 1", "Membres du jury", "Signature :")
                .doesNotContain("Filière", "Semestre", "Session", "Date d'édition", "Éléments", "Décisions du jury");
    }

    @Test
    void afficheLaMoyenneSansLArrondir() throws IOException {
        assertThat(texte(pv(StatutPv.PROVISOIRE, List.of(ligne("1", "A", new BigDecimal("9.5")),
                ligne("2", "B", new BigDecimal("9.996")))))).contains("9,50", "9,996");
    }

    @Test
    void remplaceLesCaracteresAbsentsDeLaPolice() {
        assertThat(PvPdfGenerator.imprimable("Şahin\tمريم é œ €")).isEqualTo("Sahin ???? é œ €");
    }
}
