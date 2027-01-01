package ma.eniad.gestion.reclamation.web;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ma.eniad.gestion.reclamation.service.ReclamationService;
import ma.eniad.gestion.reclamation.web.error.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ReclamationEcritureControllerTest {

    @Test
    void unMotifTropCourtDonne400() throws Exception {
        ReclamationService service = mock(ReclamationService.class);
        var mockMvc = MockMvcBuilders.standaloneSetup(new ReclamationEcritureController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(post("/api/reclamations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pvId\":1,\"elementCode\":\"AIIR2505\",\"motif\":\"court\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
