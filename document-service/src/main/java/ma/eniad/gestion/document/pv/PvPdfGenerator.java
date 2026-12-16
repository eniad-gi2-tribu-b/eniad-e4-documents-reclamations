package ma.eniad.gestion.document.pv;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PvPdfGenerator {

    private static final Font TITRE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private static final Font GRAS = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7);
    private static final Font TEXTE = FontFactory.getFont(FontFactory.HELVETICA, 7);

    public byte[] generer(PvData pv) {
        var sortie = new ByteArrayOutputStream();
        var doc = new Document(PageSize.A4.rotate(), 20, 20, 25, 35);
        var writer = PdfWriter.getInstance(doc, sortie);
        writer.setPageEvent(new PiedDePage(empreinte(pv)));
        doc.open();

        ajouterSceau(doc);

        String statut = pv.definitif() ? "DÉFINITIF" : "PROVISOIRE";
        var titre = new Paragraph("PROCÈS-VERBAL " + statut + " DE DÉLIBÉRATION", TITRE);
        titre.setAlignment(Element.ALIGN_CENTER);
        doc.add(titre);
        var infos = new Paragraph("Année universitaire " + pv.annee() + " - Session " + pv.session()
                + " - " + pv.objet() + " - PV n° " + pv.numero(), TEXTE);
        infos.setAlignment(Element.ALIGN_CENTER);
        doc.add(infos);

        int n = pv.elements().size();
        var largeurs = new float[6 + n];
        java.util.Arrays.fill(largeurs, 1f);
        largeurs[1] = 1.6f;
        largeurs[2] = 1.6f;

        var table = new PdfPTable(largeurs);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setHeaderRows(1);

        entete(table, "Numéro", "Nom", "Prénom");
        pv.elements().forEach(e -> entete(table, e));
        entete(table, "Moyenne", "Résultat", "Mention");

        for (var l : pv.lignes()) {
            ajouter(table, l.numero(), l.nom(), l.prenom());
            l.notes().forEach(note -> ajouter(table, note.note() + " " + note.resultat()));
            ajouter(table, l.moyenne(), l.resultat(), l.mention());
        }
        doc.add(table);
        doc.add(signatures());

        doc.close();
        return sortie.toByteArray();
    }

    private void ajouterSceau(Document doc) {
        var url = getClass().getResource("/images/sceau.png");
        if (url == null) {
            return;
        }
        try {
            var sceau = Image.getInstance(url);
            sceau.scaleToFit(50, 50);
            doc.add(sceau);
        } catch (IOException e) {
            throw new IllegalStateException("Sceau illisible", e);
        }
    }

    private PdfPTable signatures() {
        var table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(20);
        table.setKeepTogether(true);
        table.addCell(signature("Le président du jury :", Element.ALIGN_LEFT));
        table.addCell(signature("Les membres du jury :", Element.ALIGN_RIGHT));
        return table;
    }

    private PdfPCell signature(String texte, int alignement) {
        var cellule = new PdfPCell(new Phrase(texte, GRAS));
        cellule.setBorder(Rectangle.NO_BORDER);
        cellule.setHorizontalAlignment(alignement);
        return cellule;
    }

    private void entete(PdfPTable table, String... valeurs) {
        for (String v : valeurs) {
            var cellule = new PdfPCell(new Phrase(v, GRAS));
            cellule.setBackgroundColor(new Color(220, 220, 220));
            table.addCell(cellule);
        }
    }

    private void ajouter(PdfPTable table, String... valeurs) {
        for (String v : valeurs) {
            table.addCell(new Phrase(v, TEXTE));
        }
    }

    private String empreinte(PvData pv) {
        try {
            var hash = MessageDigest.getInstance("SHA-256")
                    .digest(pv.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash).substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static class PiedDePage extends PdfPageEventHelper {
        private final String empreinte;

        PiedDePage(String empreinte) {
            this.empreinte = empreinte;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document doc) {
            var date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            var texte = "Page " + writer.getPageNumber() + " - Généré le " + date
                    + " - SHA-256 : " + empreinte;
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER,
                    new Phrase(texte, TEXTE), doc.getPageSize().getWidth() / 2, 15, 0);
        }
    }
}