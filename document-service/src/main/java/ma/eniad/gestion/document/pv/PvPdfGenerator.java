package ma.eniad.gestion.document.pv;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.encoding.GlyphList;
import org.apache.pdfbox.pdmodel.font.encoding.WinAnsiEncoding;
import org.springframework.stereotype.Component;

/** Transforme les données d'un PV en PDF (A4), avec autant de pages que nécessaire. */
@Component
public class PvPdfGenerator {

    private static final PDFont NORMAL = PDType1Font.HELVETICA;
    private static final PDFont GRAS = PDType1Font.HELVETICA_BOLD;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final float MARGE = 40;
    private static final float HAUT = PDRectangle.A4.getHeight() - MARGE;
    private static final float BAS = 60;
    private static final float TAILLE = 9;
    private static final float INTERLIGNE = 12;
    private static final float ESPACE_CELLULE = 4;

    private static final String[] TITRES = {"N°", "Numéro", "Nom", "Prénom", "Moyenne", "Résultat", "Notes"};
    private static final float[] LARGEURS = {25, 55, 85, 75, 48, 62, 165};

    // Libellés des codes de notes-service ; un code inconnu est affiché tel quel.
    private static final Map<String, String> RESULTATS = Map.of(
            "VALIDE", "Validé",
            "COMPENSE", "Compensé",
            "NON_VALIDE", "Non validé",
            "ELIMINATOIRE", "Éliminatoire");

    public byte[] generer(PvData pv) {
        try (PDDocument document = new PDDocument()) {
            document.getDocumentInformation().setTitle("PV de délibération " + pv.pvId());
            try (Redaction r = new Redaction(document)) {
                entete(r, pv);
                tableau(r, pv.lignes());
                jury(r, pv.jury());
            }
            piedsDePage(document, pv);
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            document.save(sortie);
            return sortie.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Génération du PDF du PV " + pv.pvId() + " impossible", e);
        }
    }

    private static void entete(Redaction r, PvData pv) throws IOException {
        r.ligne(GRAS, 11, "ENIAD");
        r.y -= 10;
        r.ligne(GRAS, 16, "Procès-verbal de délibération");
        r.ligne(GRAS, 11, pv.statut() == StatutPv.DEFINITIF ? "PV DÉFINITIF" : "PV PROVISOIRE");
        r.y -= 6;
        r.ligne(NORMAL, 10, "PV n° " + pv.pvId() + "   -   Année universitaire : " + pv.anneeUniversitaire());
        information(r, "Filière", pv.filiere());
        information(r, "Semestre", pv.semestre());
        information(r, "Session", pv.session());
        information(r, "Date de délibération",
                pv.dateDeliberation() == null ? null : DATE.format(pv.dateDeliberation()));
        r.ligne(NORMAL, 10, "Nombre d'étudiants : " + pv.lignes().size());
        r.y -= 8;
    }

    // Informations que notes-service ne fournit pas toujours : sans valeur, la ligne n'est pas écrite.
    private static void information(Redaction r, String nom, String contenu) throws IOException {
        if (contenu != null && !contenu.isBlank()) {
            r.ligne(NORMAL, 10, nom + " : " + contenu);
        }
    }

    private static void tableau(Redaction r, List<LignePv> lignes) throws IOException {
        r.rangee(GRAS, TITRES);
        int rang = 1;
        for (LignePv l : lignes) {
            String[] cellules = {String.valueOf(rang++), valeur(l.numero()), valeur(l.nom()),
                valeur(l.prenom()), nombre(l.moyenne()), resultat(l.resultat()), notes(l.notes())};
            if (r.manqueDePlace(hauteur(NORMAL, cellules))) {
                r.nouvellePage();
                r.rangee(GRAS, TITRES);
            }
            r.rangee(NORMAL, cellules);
        }
    }

    private static void jury(Redaction r, List<String> membres) throws IOException {
        if (membres.isEmpty()) {
            return;
        }
        r.y -= 20;
        // Le titre ne reste pas seul en bas de page.
        if (r.manqueDePlace(60)) {
            r.nouvellePage();
        }
        r.ligne(GRAS, 11, "Membres du jury et signatures");
        for (String membre : membres) {
            r.y -= 10;
            r.ligne(NORMAL, 10, membre + " : ______________________________");
        }
    }

    // Écrits à la fin, quand le nombre total de pages est connu.
    private static void piedsDePage(PDDocument document, PvData pv) throws IOException {
        int total = document.getNumberOfPages();
        for (int i = 0; i < total; i++) {
            try (PDPageContentStream flux = new PDPageContentStream(document, document.getPage(i),
                    PDPageContentStream.AppendMode.APPEND, true, true)) {
                texte(flux, NORMAL, 8, MARGE, 35, "PV n° " + pv.pvId() + " - "
                        + (pv.statut() == StatutPv.DEFINITIF ? "définitif" : "provisoire")
                        + " - page " + (i + 1) + " / " + total);
            }
        }
    }

    private static String valeur(String texte) {
        return texte == null || texte.isBlank() ? "-" : texte;
    }

    private static String resultat(String code) {
        return code == null ? "-" : RESULTATS.getOrDefault(code, valeur(code));
    }

    /** Une ligne par élément : "AIIR2505 : 7,00 Compensé", avec les points de jury s'il y en a. */
    private static String notes(List<NoteElement> notes) {
        if (notes.isEmpty()) {
            return "-";
        }
        return notes.stream()
                .map(n -> valeur(n.elementCode()) + " : " + nombre(n.valeur()) + " " + resultat(n.resultat())
                        + (n.pointsJury() == null || n.pointsJury().signum() == 0
                                ? "" : " (jury : " + nombre(n.pointsJury()) + ")"))
                .collect(Collectors.joining("\n"));
    }

    /** Au moins deux décimales, sans jamais arrondir la valeur reçue. */
    private static String nombre(BigDecimal nombre) {
        if (nombre == null) {
            return "-";
        }
        return (nombre.scale() < 2 ? nombre.setScale(2) : nombre).toPlainString().replace('.', ',');
    }

    private static void texte(PDPageContentStream flux, PDFont police, float taille, float x, float y,
                              String texte) throws IOException {
        flux.beginText();
        flux.setFont(police, taille);
        flux.newLineAtOffset(x, y);
        flux.showText(imprimable(texte));
        flux.endText();
    }

    /**
     * La police standard couvre le français. Pour les autres lettres accentuées on garde la lettre
     * sans son accent, et à défaut on écrit '?', car PDFBox lèverait une exception.
     */
    static String imprimable(String texte) {
        StringBuilder resultat = new StringBuilder();
        Normalizer.normalize(texte, Normalizer.Form.NFC).codePoints().forEach(c -> {
            if (Character.isWhitespace(c) || Character.isSpaceChar(c) || Character.isISOControl(c)) {
                resultat.append(' ');
            } else if (dansLaPolice(c)) {
                resultat.appendCodePoint(c);
            } else {
                int base = Normalizer.normalize(Character.toString(c), Normalizer.Form.NFD).codePointAt(0);
                resultat.append(dansLaPolice(base) ? Character.toString(base) : "?");
            }
        });
        return resultat.toString();
    }

    private static boolean dansLaPolice(int c) {
        return WinAnsiEncoding.INSTANCE.contains(GlyphList.getAdobeGlyphList().codePointToName(c));
    }

    private static float largeur(PDFont police, float taille, String texte) throws IOException {
        return police.getStringWidth(texte) / 1000 * taille;
    }

    /** Coupe un texte trop long en plusieurs lignes : dans un PV, un nom n'est jamais tronqué. */
    private static List<String> couper(PDFont police, float taille, String texte, float max) throws IOException {
        List<String> lignes = new ArrayList<>();
        for (String ligne : texte.split("\n")) {
            couperLigne(police, taille, ligne, max, lignes);
        }
        return lignes;
    }

    private static void couperLigne(PDFont police, float taille, String texte, float max, List<String> lignes)
            throws IOException {
        String reste = imprimable(texte).strip();
        while (largeur(police, taille, reste) > max) {
            int fin = reste.length();
            while (fin > 1 && largeur(police, taille, reste.substring(0, fin)) > max) {
                fin--;
            }
            int espace = reste.lastIndexOf(' ', fin);
            int coupure = espace > 0 ? espace : fin;
            lignes.add(reste.substring(0, coupure).strip());
            reste = reste.substring(coupure).strip();
        }
        lignes.add(reste);
    }

    private static float hauteur(PDFont police, String[] cellules) throws IOException {
        int lignes = 1;
        for (int i = 0; i < cellules.length; i++) {
            lignes = Math.max(lignes,
                    couper(police, TAILLE, cellules[i], LARGEURS[i] - 2 * ESPACE_CELLULE).size());
        }
        return lignes * INTERLIGNE + ESPACE_CELLULE;
    }

    /** Position d'écriture courante : page ouverte et hauteur restante. */
    private static final class Redaction implements AutoCloseable {

        private final PDDocument document;
        private PDPageContentStream flux;
        private float y;

        Redaction(PDDocument document) throws IOException {
            this.document = document;
            nouvellePage();
        }

        void nouvellePage() throws IOException {
            close();
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            flux = new PDPageContentStream(document, page);
            y = HAUT;
        }

        boolean manqueDePlace(float hauteur) {
            return y - hauteur < BAS;
        }

        void ligne(PDFont police, float taille, String contenu) throws IOException {
            for (String morceau : couper(police, taille, contenu, PDRectangle.A4.getWidth() - 2 * MARGE)) {
                if (manqueDePlace(taille + 5)) {
                    nouvellePage();
                }
                y -= taille + 5;
                texte(flux, police, taille, MARGE, y, morceau);
            }
        }

        void rangee(PDFont police, String[] cellules) throws IOException {
            float hauteur = hauteur(police, cellules);
            float x = MARGE;
            for (int i = 0; i < cellules.length; i++) {
                flux.addRect(x, y - hauteur, LARGEURS[i], hauteur);
                flux.stroke();
                float ligneY = y - INTERLIGNE + 1;
                for (String morceau : couper(police, TAILLE, cellules[i], LARGEURS[i] - 2 * ESPACE_CELLULE)) {
                    texte(flux, police, TAILLE, x + ESPACE_CELLULE, ligneY, morceau);
                    ligneY -= INTERLIGNE;
                }
                x += LARGEURS[i];
            }
            y -= hauteur;
        }

        @Override
        public void close() throws IOException {
            if (flux != null) {
                flux.close();
            }
        }
    }
}
