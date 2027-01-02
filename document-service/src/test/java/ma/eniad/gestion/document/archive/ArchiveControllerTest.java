package ma.eniad.gestion.document.archive;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class ArchiveControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    private RequestPostProcessor role(String role) {
        return jwt().jwt(j -> j.claim("preferred_username", "direction01"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private UUID unDocument(String annee) {
        var id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO document (id, type, annee_universitaire, version, nom_fichier, type_mime,
                    taille_octets, sha256, cle_stockage, date_generation, genere_par)
                VALUES (?, 'PV_DEFINITIF', ?, 1, 'pv.pdf', 'application/pdf', 10, 'abc', 'cle',
                    CURRENT_TIMESTAMP, 'scolarite01')
                """, id, annee);
        return id;
    }

    private boolean estArchive(UUID id) {
        return jdbc.queryForObject("SELECT archive FROM document WHERE id = ?", Boolean.class, id);
    }

    @Test
    void cloture_et_archive_seulement_l_annee_demandee() throws Exception {
        var concerne = unDocument("2025-2026");
        var autre = unDocument("2024-2025");

        mvc.perform(post("/api/archives/2025-2026/cloture").with(role("DIRECTION")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clotureePar").value("direction01"));

        assertThat(estArchive(concerne)).isTrue();
        assertThat(estArchive(autre)).isFalse();
    }

    @Test
    void refuse_une_seconde_cloture() throws Exception {
        mvc.perform(post("/api/archives/2025-2026/cloture").with(role("DIRECTION")))
                .andExpect(status().isOk());

        mvc.perform(post("/api/archives/2025-2026/cloture").with(role("DIRECTION")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ANNEE_DEJA_CLOTUREE"));
    }

    @Test
    void refuse_si_un_pv_n_est_pas_definitif() throws Exception {
        var document = unDocument("2026-2027");

        mvc.perform(post("/api/archives/2026-2027/cloture").with(role("DIRECTION")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PV_NON_DEFINITIF"));

        assertThat(estArchive(document)).isFalse();
    }

    @Test
    void refuse_le_role_scolarite() throws Exception {
        mvc.perform(post("/api/archives/2025-2026/cloture").with(role("SCOLARITE")))
                .andExpect(status().isForbidden());
    }
}
