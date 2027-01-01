package ma.eniad.gestion.document.pv;

import java.math.BigDecimal;

/** Décision prise par le jury pour la note d'un étudiant. */
public record DecisionJury(String numero, String elementCode, String decision, BigDecimal pointsJury, String motif) {
}
