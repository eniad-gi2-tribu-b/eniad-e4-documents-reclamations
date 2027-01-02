package ma.eniad.gestion.document.archive;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@Transactional
class ArchiveConsultationTest {

    // Année réservée à ces tests : pas de mélange avec d'autres données.
    private static final String ANNEE = "1999-2000";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    private RequestPostProcessor role(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private void unDocument(String type, boolean archive) {
        jdbc.update("""
                INSERT INTO document (id, type, annee_universitaire, version, nom_fichier, type_mime,
                    taille_octets, sha256, cle_stockage, date_generation, genere_par, archive)
                VALUES (?, ?, ?, 1, 'doc.pdf', 'application/pdf', 10, 'abc', 'cle',
                    CURRENT_TIMESTAMP, 'scolarite01', ?)
                """, UUID.randomUUID(), type, ANNEE, archive);
    }

    @Test
    void ne_retourne_que_les_documents_archives_du_type_demande() throws Exception {
        unDocument("PV_DEFINITIF", true);
        unDocument("PV_DEFINITIF", false);
        unDocument("RELEVE_NOTES", true);

        mvc.perform(get("/api/archives").param("annee", ANNEE).param("type", "PV_DEFINITIF")
                        .with(role("SCOLARITE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].type").value("PV_DEFINITIF"))
                .andExpect(jsonPath("$.content[0].archive").value(true));
    }

    @Test
    void pagine_les_resultats() throws Exception {
        unDocument("PV_DEFINITIF", true);
        unDocument("RELEVE_NOTES", true);

        mvc.perform(get("/api/archives").param("annee", ANNEE).param("size", "1")
                        .with(role("DIRECTION")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void refuse_un_type_inconnu() throws Exception {
        mvc.perform(get("/api/archives").param("type", "AUTRE").with(role("SCOLARITE")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("TYPE_INVALIDE"));
    }

    @Test
    void refuse_un_etudiant() throws Exception {
        mvc.perform(get("/api/archives").with(role("ETUDIANT")))
                .andExpect(status().isForbidden());
    }
}
