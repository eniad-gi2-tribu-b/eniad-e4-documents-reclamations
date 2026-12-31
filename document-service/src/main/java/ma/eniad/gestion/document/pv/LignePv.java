package ma.eniad.gestion.document.pv;

import java.math.BigDecimal;
import java.util.List;

/** Résultat d'un étudiant dans le PV : moyenne et résultat du semestre, puis ses notes par élément. */
public record LignePv(String numero, String nom, String prenom, BigDecimal moyenne, String resultat,
                      List<NoteElement> notes) {

    public LignePv {
        notes = List.copyOf(notes);
    }
}
