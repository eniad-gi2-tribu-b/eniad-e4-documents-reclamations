package ma.eniad.gestion.reclamation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("local")
class SecuriteTest {

    @Autowired
    WebApplicationContext wac;

    @MockitoBean
    JwtDecoder jwtDecoder;

    private MockMvc mockMvc() {
        return MockMvcBuilders
                .webAppContextSetup(wac)
                .apply(springSecurity())  // ← INDISPENSABLE
                .build();
    }

    @Test
    void sansJetonRefuse() throws Exception {
        mockMvc().perform(get("/test/protege"))
                 .andExpect(status().isUnauthorized());
    }

    @Test
    void santePublique() throws Exception {
        mockMvc().perform(get("/actuator/health"))
                 .andExpect(status().isOk());
    }
}