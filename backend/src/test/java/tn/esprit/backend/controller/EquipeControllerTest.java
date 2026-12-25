package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EquipeController.class)
class EquipeControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private IEquipeService service;

    @Test
    void allRenvoieLaListe() throws Exception {
        given(service.getAllEquipes()).willReturn(List.of(exemple()));

        mvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("DevOps"));
    }

    @Test
    void getRenvoieUnElement() throws Exception {
        given(service.getEquipeById(1L)).willReturn(exemple());

        mvc.perform(get("/equipe/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("DevOps"));
    }

    @Test
    void addTransmetLeJsonAuService() throws Exception {
        given(service.addEquipe(any(Equipe.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"DevOps\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("DevOps"));
    }

    @Test
    void updateTransmetLeJsonAuService() throws Exception {
        given(service.updateEquipe(any(Equipe.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(put("/equipe/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Modifie\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Modifie"));
    }

    @Test
    void lEntrepriseEstDesigneeSeulementParSonId() throws Exception {
        given(service.addEquipe(any(Equipe.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"DevOps\",\"entreprise\":{\"id\":5,\"nom\":\"Pirate\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entreprise.id").value(5))
                .andExpect(jsonPath("$.entreprise.nom").isEmpty());
    }

    @Test
    void uneEntrepriseSansIdEstIgnoree() throws Exception {
        given(service.addEquipe(any(Equipe.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"DevOps\",\"entreprise\":{}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entreprise").isEmpty());
    }

    @Test
    void deleteAppelleLeService() throws Exception {
        mvc.perform(delete("/equipe/delete/1")).andExpect(status().isOk());

        verify(service).deleteEquipe(1L);
    }

    @Test
    void byEntrepriseRenvoieLesEquipesDeLEntreprise() throws Exception {
        given(service.getEquipesByEntreprise(5L)).willReturn(List.of(exemple()));

        mvc.perform(get("/equipe/by-entreprise/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("DevOps"));
    }

    @Test
    void lesAffectationsPassentLesIdentifiantsDansLeBonOrdre() throws Exception {
        given(service.assignEquipeToEntreprise(1L, 5L)).willReturn(exemple());
        given(service.assignEquipeToProjet(1L, 7L)).willReturn(exemple());

        mvc.perform(put("/equipe/assign-entreprise/1/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
        mvc.perform(put("/equipe/assign-projet/1/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    private static Equipe exemple() {
        Equipe equipe = new Equipe();
        equipe.setId(1L);
        equipe.setNom("DevOps");
        return equipe;
    }
}
