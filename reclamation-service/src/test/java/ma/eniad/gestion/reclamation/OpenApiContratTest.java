package ma.eniad.gestion.reclamation;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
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
class OpenApiContratTest {

    @Autowired
    WebApplicationContext wac;

    @MockitoBean
    JwtDecoder jwtDecoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac).apply(springSecurity()).build();
    }

    @Test
    void laDocumentationEstAccessibleSansJeton() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists());
    }

    @Test
    void leSchemaBearerEstDeclare() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.components.securitySchemes.bearer.scheme").value("bearer"));
    }

    @Test
    void lesEndpointsDeConsultationSontDocumentes() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/reclamations'].get").exists())
                .andExpect(jsonPath("$.paths['/api/reclamations/moi'].get").exists())
                .andExpect(jsonPath("$.paths['/api/reclamations/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/reclamations/fenetres/{pvId}'].get").exists());
    }

    @Test
    void laListeDocumenteSesFiltres() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.paths['/api/reclamations'].get.parameters[?(@.name=='pvId')]").exists())
                .andExpect(jsonPath("$.paths['/api/reclamations'].get.parameters[?(@.name=='statut')]").exists())
                .andExpect(jsonPath("$.paths['/api/reclamations'].get.parameters[?(@.name=='elementCode')]").exists())
                .andExpect(jsonPath("$.paths['/api/reclamations'].get.parameters[?(@.name=='enRetard')]").exists());
    }
    @Test
    void lesEndpointsDEcritureSontDocumentes() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/reclamations'].post").exists())
                .andExpect(jsonPath("$.paths['/api/reclamations/{id}/prise-en-charge'].patch").exists())
                .andExpect(jsonPath("$.paths['/api/reclamations/{id}/decision'].post").exists());
    }
}