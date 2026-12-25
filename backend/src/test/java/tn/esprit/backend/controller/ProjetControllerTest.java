package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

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

@WebMvcTest(ProjetController.class)
class ProjetControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private IProjetService service;

    @Test
    void allRenvoieLaListe() throws Exception {
        given(service.getAllProjets()).willReturn(List.of(exemple()));

        mvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].sujet").value("Jenkins"));
    }

    @Test
    void getRenvoieUnElement() throws Exception {
        given(service.getProjetById(1L)).willReturn(exemple());

        mvc.perform(get("/projet/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("Jenkins"));
    }

    @Test
    void addTransmetLeJsonAuService() throws Exception {
        given(service.addProjet(any(Projet.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(post("/projet/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sujet\":\"Jenkins\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("Jenkins"));
    }

    @Test
    void updateTransmetLeJsonAuService() throws Exception {
        given(service.updateProjet(any(Projet.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"sujet\":\"Modifie\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("Modifie"));
    }

    @Test
    void deleteAppelleLeService() throws Exception {
        mvc.perform(delete("/projet/delete/1")).andExpect(status().isOk());

        verify(service).deleteProjet(1L);
    }

    private static Projet exemple() {
        Projet projet = new Projet();
        projet.setId(1L);
        projet.setSujet("Jenkins");
        return projet;
    }
}
