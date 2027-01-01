package ma.eniad.gestion.document.web.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Teste le format ProblemDetail avec un contrôleur factice, sans démarrer Spring. */
class GlobalExceptionHandlerTest {

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ControleurDeTest())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void pvIntrouvableDonne404AuFormatDuContrat() throws Exception {
        mockMvc.perform(get("/test/introuvable"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type").value("https://gestion.eniad/erreurs/pv-introuvable"))
                .andExpect(jsonPath("$.title").value("PV introuvable"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Aucun PV avec l'identifiant 7."))
                .andExpect(jsonPath("$.instance").value("/test/introuvable"))
                .andExpect(jsonPath("$.code").value("PV_INTROUVABLE"));
    }

    @Test
    void notesServiceEnPanneDonne503() throws Exception {
        mockMvc.perform(get("/test/panne"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("NOTES_SERVICE_INDISPONIBLE"));
    }

    @Test
    void pvNonPublieDonne409() throws Exception {
        mockMvc.perform(get("/test/non-publie"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PV_NON_PUBLIE"));
    }

    @RestController
    static class ControleurDeTest {

        @GetMapping("/test/introuvable")
        void introuvable() {
            throw new PvIntrouvableException(7L);
        }

        @GetMapping("/test/non-publie")
        void nonPublie() {
            throw new PvNonPublieException(7L, "DELIBERE");
        }

        @GetMapping("/test/panne")
        void panne() {
            throw new NotesServiceIndisponibleException(new RuntimeException("connexion refusée"));
        }
    }
}
