package ma.eniad.gestion.document.client;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.eniad.gestion.document.pv.DecisionJury;
import ma.eniad.gestion.document.pv.ElementPv;
import ma.eniad.gestion.document.pv.LignePv;
import ma.eniad.gestion.document.pv.NoteElement;
import ma.eniad.gestion.document.pv.PvData;
import ma.eniad.gestion.document.pv.StatutPv;
import ma.eniad.gestion.document.web.error.PvIntrouvableException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Version SIMULÉE : faux PV, sans appel à notes-service. PV 1 = provisoire, PV 2 = définitif,
 * tout autre identifiant = introuvable.
 * Jamais active par défaut : il faut demander eniad.clients.mode=simule (fait dans le profil local),
 * pour ne pas produire un PV officiel avec de fausses notes.
 */
@Component
@ConditionalOnProperty(name = "eniad.clients.mode", havingValue = "simule")
public class NotesClientSimule implements NotesClient {

    private static final String[] NOMS = {"BÉNALI", "EL FASSI", "ZÉROUAL", "AÏT LAHCEN", "OUÉDRAOGO", "NAÏMI",
        "BELKACEM", "GARÇON", "TAZI"};
    private static final String[] PRENOMS = {"Noémie", "Loïc", "Zaïnab", "François", "Hélène", "Younès", "Maëlle"};

    private static final List<ElementPv> ELEMENTS = List.of(new ElementPv("AIIR2105", "ADM SYS"),
            new ElementPv("AIIR2205", "Élément simulé B"), new ElementPv("AIIR2305", "Élément simulé C"),
            new ElementPv("AIIR2505", "RECH OPER"));

    // Assez de lignes pour que le PDF tienne sur plusieurs pages.
    private static final int NOMBRE_ETUDIANTS = 24;

    @Override
    public PvData deliberation(Long pvId) {
        if (Long.valueOf(1L).equals(pvId)) {
            return fauxPv(pvId, StatutPv.PROVISOIRE);
        }
        if (Long.valueOf(2L).equals(pvId)) {
            return fauxPv(pvId, StatutPv.DEFINITIF);
        }
        throw new PvIntrouvableException(pvId);
    }

    private static PvData fauxPv(Long pvId, StatutPv statut) {
        List<LignePv> lignes = new ArrayList<>();
        for (int i = 0; i < NOMBRE_ETUDIANTS; i++) {
            lignes.add(fausseLigne(i));
        }
        List<DecisionJury> decisions = List.of(new DecisionJury("900001", "AIIR2105", "NON_VALIDE",
                BigDecimal.ZERO, "Note éliminatoire (4/20)"));
        return new PvData(pvId, String.valueOf(pvId), statut, "2025-2026", "GI (données simulées)", "S2",
                "AIIR2005", "1", LocalDate.of(2026, 6, 24), ELEMENTS, lignes, decisions);
    }

    /** Toujours les mêmes notes d'un appel à l'autre. Seuils supposés : 12 validé, 5 éliminatoire, 10 compensé. */
    private static LignePv fausseLigne(int i) {
        BigDecimal[] valeurs = new BigDecimal[ELEMENTS.size()];
        BigDecimal somme = BigDecimal.ZERO;
        boolean eliminatoire = false;
        for (int e = 0; e < ELEMENTS.size(); e++) {
            valeurs[e] = BigDecimal.valueOf(400 + (i * 275L + e * 425L) % 1450, 2);
            somme = somme.add(valeurs[e]);
            eliminatoire |= valeurs[e].intValue() < 5;
        }
        BigDecimal moyenne = somme.divide(BigDecimal.valueOf(ELEMENTS.size()), 2, RoundingMode.HALF_UP);
        boolean semestreValide = !eliminatoire && moyenne.intValue() >= 10;

        List<NoteElement> notes = new ArrayList<>();
        for (int e = 0; e < ELEMENTS.size(); e++) {
            int partieEntiere = valeurs[e].intValue();
            String resultat = partieEntiere >= 12 ? "VALIDE" : partieEntiere < 5 ? "ELIMINATOIRE"
                    : semestreValide ? "COMPENSE" : "NON_VALIDE";
            notes.add(new NoteElement(ELEMENTS.get(e).code(), valeurs[e], resultat, BigDecimal.ZERO));
        }
        return new LignePv(String.valueOf(900001 + i), NOMS[i % NOMS.length], PRENOMS[i % PRENOMS.length],
                moyenne, semestreValide ? "VALIDE" : "NON_VALIDE",
                semestreValide && moyenne.intValue() >= 12 ? "Assez bien" : null, notes);
    }
}
