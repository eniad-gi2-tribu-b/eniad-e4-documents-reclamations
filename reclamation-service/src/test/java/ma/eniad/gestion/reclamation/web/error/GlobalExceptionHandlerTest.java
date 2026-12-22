//marwa
package ma.eniad.gestion.reclamation.web.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Teste le format ProblemDetail avec un contrôleur factice, sans démarrer Spring. */
class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ControleurDeTest())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void horsDelaiDonne409AuFormatDuContrat() throws Exception {
        mockMvc.perform(get("/test/hors-delai"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type").value("https://gestion.eniad/erreurs/reclamation-hors-delai"))
                .andExpect(jsonPath("$.title").value("Réclamation hors délai"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail")
                        .value("Le délai de réclamation pour ce PV a expiré le 2026-06-25T13:08:00Z."))
                .andExpect(jsonPath("$.instance").value("/test/hors-delai"))
                .andExpect(jsonPath("$.code").value("RECLAMATION_HORS_DELAI"));
    }

    @Test
    void doublonDonne409() throws Exception {
        mockMvc.perform(get("/test/doublon"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("RECLAMATION_DEJA_DEPOSEE"));
    }

    @Test
    void introuvableDonne404() throws Exception {
        mockMvc.perform(get("/test/introuvable"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECLAMATION_INTROUVABLE"));
    }

    @Test
    void accesRefuseDonne403() throws Exception {
        mockMvc.perform(get("/test/acces-refuse"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCES_REFUSE"));
    }

    @Test
    void decisionDejaPriseDonne409() throws Exception {
        mockMvc.perform(get("/test/decision-deja-prise"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DECISION_DEJA_PRISE"));
    }

    @Test
    void erreurDeValidationDonne400AvecLaListeDesChamps() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motif\":\"trop court\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERREUR"))
                .andExpect(jsonPath("$.instance").value("/test/validation"))
                .andExpect(jsonPath("$.erreurs[0].champ").value("motif"))
                .andExpect(jsonPath("$.erreurs[0].message").isNotEmpty());
    }

    @Test
    void corpsIllisibleDonne400() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{pas du json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CORPS_ILLISIBLE"));
    }

    @Test
    void parametreDeMauvaisTypeDonne400() throws Exception {
        mockMvc.perform(get("/test/parametre").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRE_INVALIDE"))
                .andExpect(jsonPath("$.detail").value("Le paramètre 'page' a une valeur invalide : 'abc'."));
    }

    // ----- contrôleur factice -----

    record CorpsTest(@NotBlank @Size(min = 20, max = 2000) String motif) {
    }

    @RestController
    @RequestMapping("/test")
    static class ControleurDeTest {

        @GetMapping("/hors-delai")
        void horsDelai() {
            throw new ReclamationHorsDelaiException(Instant.parse("2026-06-25T13:08:00Z"));
        }

        @GetMapping("/doublon")
        void doublon() {
            throw new ReclamationDejaDeposeeException("ELP-01");
        }

        @GetMapping("/introuvable")
        void introuvable() {
            throw new ReclamationIntrouvableException(42L);
        }

        @GetMapping("/acces-refuse")
        void accesRefuse() {
            throw new AccesRefuseException();
        }

        @GetMapping("/decision-deja-prise")
        void decisionDejaPrise() {
            throw new DecisionDejaPriseException(42L);
        }

        @PostMapping("/validation")
        void valider(@Valid @RequestBody CorpsTest corps) {
        }

        @GetMapping("/parametre")
        void parametre(@RequestParam Integer page) {
        }
    }
}