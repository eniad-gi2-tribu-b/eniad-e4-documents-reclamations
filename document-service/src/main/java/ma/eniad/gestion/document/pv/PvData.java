package ma.eniad.gestion.document.pv;

import java.util.List;

public record PvData(String annee, String session, String objet, int numero,
                     boolean definitif, List<String> elements, List<Ligne> lignes) {

    public record Ligne(String numero, String nom, String prenom, List<NoteElement> notes,
                        String moyenne, String resultat, String mention) {
    }

    public record NoteElement(String note, String resultat) {
    }
}