package ma.eniad.gestion.reclamation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class SecuriteRolesTest {

    @Autowired
    MockMvc mvc;

    private static SimpleGrantedAuthority role(String nom) {
        return new SimpleGrantedAuthority("ROLE_" + nom);
    }

    @Test
    void enseignantNAPasMesReclamations() throws Exception {
        mvc.perform(get("/api/reclamations/moi").with(jwt().authorities(role("ENSEIGNANT"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void etudiantNePeutPasLister() throws Exception {
        mvc.perform(get("/api/reclamations").with(jwt().authorities(role("ETUDIANT"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void etudiantNePeutPasPrendreEnCharge() throws Exception {
        mvc.perform(patch("/api/reclamations/1/prise-en-charge").with(jwt().authorities(role("ETUDIANT"))))
                .andExpect(status().isForbidden());
    }
}
