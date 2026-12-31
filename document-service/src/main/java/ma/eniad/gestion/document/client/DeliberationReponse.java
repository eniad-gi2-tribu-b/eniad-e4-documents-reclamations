package ma.eniad.gestion.document.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import ma.eniad.gestion.document.pv.LignePv;
import ma.eniad.gestion.document.pv.NoteElement;
import ma.eniad.gestion.document.pv.PvData;
import ma.eniad.gestion.document.pv.StatutPv;
import ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException;

/**
 * JSON de GET /api/pv/{id}/deliberation (notes-service), d'après l'exemple PROVISOIRE reçu le 31/12/2026
 * (src/test/resources/notes-service/deliberation-exemple-provisoire.json).
 *
 * <p>À CONFIRMER avec l'équipe de notes-service :
 * <ul>
 *   <li>anneeUniversitaire est ABSENTE de l'exemple alors qu'elle est obligatoire dans la table document :
 *       sans elle, la génération est refusée ;</li>
 *   <li>filiere, semestre, session, dateDeliberation et jury sont absents aussi : noms supposés, facultatifs ;</li>
 *   <li>statutPv : l'exemple contient DELIBERE, traité ici comme un PV provisoire.</li>
 * </ul>
 * Les autres champs (seuils, statistiques, divergences) ne sont pas utilisés.
 * Si le JSON change, seule cette classe est à modifier.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record DeliberationReponse(String statutPv, String anneeUniversitaire, String filiere, String semestre,
                           String session, LocalDate dateDeliberation, List<String> jury,
                           List<Ligne> lignes) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Ligne(String etudiantNumero, String nom, String prenom, BigDecimal moyenneSemestre,
                 String resultatSemestre, List<Note> notes) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Note(String elementCode, BigDecimal valeur, String resultat, BigDecimal pointsJury) {
    }

    /** Refuse une réponse sans les champs indispensables, plutôt que de produire un PV vide ou faux. */
    PvData versPvData(Long pvId) {
        if (anneeUniversitaire == null || !anneeUniversitaire.matches("\\d{4}-\\d{4}")) {
            throw inexploitable(pvId, "anneeUniversitaire");
        }
        if (lignes == null || lignes.stream().anyMatch(l -> l == null || l.etudiantNumero() == null)) {
            throw inexploitable(pvId, "lignes");
        }
        List<String> membres = jury == null ? List.of() : jury.stream().filter(Objects::nonNull).toList();
        return new PvData(pvId, versStatut(pvId), anneeUniversitaire, filiere, semestre, session,
                dateDeliberation, membres, lignes.stream().map(DeliberationReponse::versLigne).toList());
    }

    private static LignePv versLigne(Ligne l) {
        List<NoteElement> notes = l.notes() == null ? List.of() : l.notes().stream()
                .filter(Objects::nonNull)
                .map(n -> new NoteElement(n.elementCode(), n.valeur(), n.resultat(), n.pointsJury()))
                .toList();
        return new LignePv(l.etudiantNumero(), l.nom(), l.prenom(), l.moyenneSemestre(), l.resultatSemestre(),
                notes);
    }

    private StatutPv versStatut(Long pvId) {
        return switch (statutPv == null ? "" : statutPv) {
            case "DELIBERE", "PROVISOIRE" -> StatutPv.PROVISOIRE;
            case "DEFINITIF" -> StatutPv.DEFINITIF;
            default -> throw inexploitable(pvId, "statutPv");
        };
    }

    private static NotesServiceIndisponibleException inexploitable(Long pvId, String champ) {
        return new NotesServiceIndisponibleException("La réponse du service des notes pour le PV " + pvId
                + " est inexploitable (champ '" + champ + "' absent ou inattendu).");
    }
}
