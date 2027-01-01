package ma.eniad.gestion.document.pv;

import java.math.BigDecimal;

/** Note d'un étudiant dans un élément, avec les points ajoutés par le jury. */
public record NoteElement(String elementCode, BigDecimal valeur, String resultat, BigDecimal pointsJury) {
}
