package ma.eniad.gestion.document.pv;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PvPdfGenerator {

    private static final Font TITRE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private static final Font TEXTE = FontFactory.getFont(FontFactory.HELVETICA, 7);

    public byte[] generer(PvData pv) {
        var sortie = new ByteArrayOutputStream();
        var doc = new Document(PageSize.A4.rotate(), 20, 20, 25, 25);
        PdfWriter.getInstance(doc, sortie);
        doc.open();

        String statut = pv.definitif() ? "DÉFINITIF" : "PROVISOIRE";
        doc.add(new Paragraph("PROCÈS-VERBAL " + statut + " DE DÉLIBÉRATION", TITRE));
        doc.add(new Paragraph("Année universitaire " + pv.annee() + " - Session " + pv.session()
                + " - " + pv.objet() + " - PV n° " + pv.numero(), TEXTE));

        var table = new PdfPTable(6 + pv.elements().size());
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setHeaderRows(1);

        ajouter(table, "Numéro", "Nom", "Prénom");
        pv.elements().forEach(e -> ajouter(table, e));
        ajouter(table, "Moyenne", "Résultat", "Mention");

        for (var l : pv.lignes()) {
            ajouter(table, l.numero(), l.nom(), l.prenom());
            l.notes().forEach(n -> ajouter(table, n.note() + " " + n.resultat()));
            ajouter(table, l.moyenne(), l.resultat(), l.mention());
        }
        doc.add(table);

        doc.add(new Paragraph("\nLe président du jury :                    "
                + "                    Les membres du jury :", TEXTE));
        doc.close();
        return sortie.toByteArray();
    }

    private void ajouter(PdfPTable table, String... valeurs) {
        for (String v : valeurs) {
            table.addCell(new Phrase(v, TEXTE));
        }
    }
}