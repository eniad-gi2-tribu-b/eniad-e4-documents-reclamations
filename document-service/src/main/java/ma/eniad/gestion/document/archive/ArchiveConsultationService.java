package ma.eniad.gestion.document.archive;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Lecture seule, en SQL : ne dépend pas de l'entité Document (encore sur une autre branche).
@Service
public class ArchiveConsultationService {

    private static final Set<String> TYPES = Set.of(
            "PV_PROVISOIRE", "PV_DEFINITIF", "RELEVE_NOTES", "ATTESTATION_REUSSITE",
            "LISTE_REDOUBLANTS_PDF", "LISTE_REDOUBLANTS_XLSX", "PIECE_RECLAMATION");

    private static final int TAILLE_MAX = 100;

    private final NamedParameterJdbcTemplate jdbc;

    public ArchiveConsultationService(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public PageArchives consulter(String annee, String type, int page, int size) {
        int numero = Math.max(page, 0);
        int taille = Math.min(Math.max(size, 1), TAILLE_MAX);

        var filtre = new StringBuilder(" FROM document WHERE archive = TRUE");
        var parametres = new MapSqlParameterSource();
        if (annee != null && !annee.isBlank()) {
            filtre.append(" AND annee_universitaire = :annee");
            parametres.addValue("annee", annee);
        }
        if (type != null && !type.isBlank()) {
            if (!TYPES.contains(type)) {
                throw new ArchiveException(HttpStatus.BAD_REQUEST, "TYPE_INVALIDE",
                        "Type de document inconnu : " + type);
            }
            filtre.append(" AND type = :type");
            parametres.addValue("type", type);
        }

        long total = jdbc.queryForObject("SELECT COUNT(*)" + filtre, parametres, Long.class);

        parametres.addValue("limite", taille);
        parametres.addValue("decalage", (long) numero * taille);
        var contenu = jdbc.query(
                "SELECT *" + filtre + " ORDER BY date_generation DESC, id LIMIT :limite OFFSET :decalage",
                parametres,
                (rs, ligne) -> lire(rs));

        int pages = (int) ((total + taille - 1) / taille);
        return new PageArchives(contenu, total, pages, numero, taille);
    }

    private static DocumentArchive lire(ResultSet rs) throws SQLException {
        return new DocumentArchive(
                rs.getObject("id", UUID.class),
                rs.getString("type"),
                rs.getString("annee_universitaire"),
                rs.getObject("pv_id", Long.class),
                rs.getString("etudiant_numero"),
                rs.getInt("version"),
                rs.getString("nom_fichier"),
                rs.getString("type_mime"),
                rs.getLong("taille_octets"),
                rs.getString("sha256"),
                rs.getString("cle_stockage"),
                rs.getObject("date_generation", OffsetDateTime.class).toInstant(),
                rs.getString("genere_par"),
                rs.getBoolean("archive"));
    }
}
