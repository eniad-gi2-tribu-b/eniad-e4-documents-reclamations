package ma.eniad.gestion.reclamation.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;
import ma.eniad.gestion.reclamation.service.ReclamationConsultationService;
import ma.eniad.gestion.reclamation.web.dto.FenetreReponse;
import ma.eniad.gestion.reclamation.web.dto.PageReponse;
import ma.eniad.gestion.reclamation.web.dto.ReclamationDetailReponse;
import ma.eniad.gestion.reclamation.web.dto.ReclamationReponse;
import ma.eniad.gestion.reclamation.web.error.AccesRefuseException;
import ma.eniad.gestion.reclamation.web.error.FenetreIntrouvableException;
import ma.eniad.gestion.reclamation.web.error.GlobalExceptionHandler;
import ma.eniad.gestion.reclamation.web.error.ReclamationIntrouvableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ReclamationConsultationControllerTest {

    private ReclamationConsultationService service;
    private MockMvc mockMvc;
    private Reclamation reclamation;

    @BeforeEach
    void setUp() {
        service = mock(ReclamationConsultationService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ReclamationConsultationController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();

        Instant depot = Instant.parse("2026-12-21T09:05:00Z");
        reclamation = new Reclamation("123456", 1L, "AIIR2505", new BigDecimal("9.50"),
                "Je demande la vérification de ma note.", null, "ens042", depot, depot.plusSeconds(86400));
        ReflectionTestUtils.setField(reclamation, "id", 15L);
    }

    @Test
    void moiRenvoieLaPageDesReclamations() throws Exception {
        when(service.mesReclamations(any(Pageable.class))).thenReturn(
                new PageReponse<>(List.of(ReclamationReponse.from(reclamation)), 1, 1, 0, 20));

        mockMvc.perform(get("/api/reclamations/moi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(15))
                .andExpect(jsonPath("$.content[0].etudiantNumero").value("123456"))
                .andExpect(jsonPath("$.content[0].statut").value("DEPOSEE"))
                .andExpect(jsonPath("$.content[0].elementCode").value("AIIR2505"));
    }

    @Test
    void moiRefuseUnNonEtudiant() throws Exception {
        when(service.mesReclamations(any(Pageable.class))).thenThrow(new AccesRefuseException());

        mockMvc.perform(get("/api/reclamations/moi"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCES_REFUSE"));
    }

    @Test
    void detailRenvoieLaReclamationEtSonHistorique() throws Exception {
        when(service.detail(15L)).thenReturn(ReclamationDetailReponse.from(reclamation, List.of()));

        mockMvc.perform(get("/api/reclamations/15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.historique").isArray());
    }

    @Test
    void detailIntrouvableDonne404() throws Exception {
        when(service.detail(99L)).thenThrow(new ReclamationIntrouvableException(99L));

        mockMvc.perform(get("/api/reclamations/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECLAMATION_INTROUVABLE"));
    }

    @Test
    void detailInterditDonne403() throws Exception {
        when(service.detail(15L)).thenThrow(new AccesRefuseException());

        mockMvc.perform(get("/api/reclamations/15"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCES_REFUSE"));
    }

    @Test
    void listeTransmetLesFiltresAuService() throws Exception {
        when(service.lister(eq(1L), eq(Statut.EN_COURS), eq("AIIR2505"), eq(true), any(Pageable.class)))
                .thenReturn(new PageReponse<>(List.of(), 0, 0, 0, 20));

        mockMvc.perform(get("/api/reclamations")
                        .param("pvId", "1")
                        .param("statut", "EN_COURS")
                        .param("elementCode", "AIIR2505")
                        .param("enRetard", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        verify(service).lister(eq(1L), eq(Statut.EN_COURS), eq("AIIR2505"), eq(true), any(Pageable.class));
    }

    @Test
    void listeAvecUnStatutInconnuDonne400() throws Exception {
        mockMvc.perform(get("/api/reclamations").param("statut", "PEUTETRE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRE_INVALIDE"));
    }

    @Test
    void fenetreRenvoieLesDatesEtLeStatutDuPv() throws Exception {
        when(service.fenetre(1L)).thenReturn(new FenetreReponse(1L, "2025-2026", "S2",
                Instant.parse("2026-12-20T10:30:00Z"), Instant.parse("2026-12-22T10:30:00Z"), "PROVISOIRE"));

        mockMvc.perform(get("/api/reclamations/fenetres/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pvId").value(1))
                .andExpect(jsonPath("$.semestreCode").value("S2"))
                .andExpect(jsonPath("$.statutPv").value("PROVISOIRE"));
    }

    @Test
    void fenetreInconnueDonne404() throws Exception {
        when(service.fenetre(7L)).thenThrow(new FenetreIntrouvableException(7L));

        mockMvc.perform(get("/api/reclamations/fenetres/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("FENETRE_INTROUVABLE"));
    }
}