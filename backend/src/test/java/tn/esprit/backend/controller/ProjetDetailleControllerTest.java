package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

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

@WebMvcTest(ProjetDetailleController.class)
class ProjetDetailleControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private IProjetDetailleService service;

    @Test
    void allRenvoieLaListe() throws Exception {
        given(service.getAllProjetsDetailles()).willReturn(List.of(exemple()));

        mvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].technologie").value("Docker"));
    }

    @Test
    void getRenvoieUnElement() throws Exception {
        given(service.getProjetDetailleById(1L)).willReturn(exemple());

        mvc.perform(get("/projet-detaille/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.technologie").value("Docker"));
    }

    @Test
    void addTransmetLeJsonAuService() throws Exception {
        given(service.addProjetDetaille(any(ProjetDetaille.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"technologie\":\"Docker\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technologie").value("Docker"));
    }

    @Test
    void updateTransmetLeJsonAuService() throws Exception {
        given(service.updateProjetDetaille(any(ProjetDetaille.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"technologie\":\"Modifie\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.technologie").value("Modifie"));
    }

    @Test
    void tousLesChampsDuFormulaireSontTransmis() throws Exception {
        given(service.addProjetDetaille(any(ProjetDetaille.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Pipeline\",\"technologie\":\"Jenkins\","
                                + "\"coutProvisoire\":1500.5,\"dateDebut\":\"2026-12-25\",\"projet\":{\"id\":7}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Pipeline"))
                .andExpect(jsonPath("$.coutProvisoire").value(1500.5))
                .andExpect(jsonPath("$.dateDebut").value("2026-12-25"))
                .andExpect(jsonPath("$.projet.id").value(7));
    }

    @Test
    void leProjetEstDesigneSeulementParSonId() throws Exception {
        given(service.updateProjetDetaille(any(ProjetDetaille.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"projet\":{\"id\":7,\"sujet\":\"Pirate\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projet.id").value(7))
                .andExpect(jsonPath("$.projet.sujet").isEmpty());
    }

    @Test
    void unProjetSansIdEstIgnore() throws Exception {
        given(service.addProjetDetaille(any(ProjetDetaille.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"technologie\":\"Docker\",\"projet\":{}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projet").isEmpty());
    }

    @Test
    void deleteAppelleLeService() throws Exception {
        mvc.perform(delete("/projet-detaille/delete/1")).andExpect(status().isOk());

        verify(service).deleteProjetDetaille(1L);
    }

    @Test
    void byProjetRenvoieLesDetailsDuProjet() throws Exception {
        given(service.getProjetDetaillesByProjet(7L)).willReturn(List.of(exemple()));

        mvc.perform(get("/projet-detaille/by-projet/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].technologie").value("Docker"));
    }

    @Test
    void lAffectationPasseLesIdentifiantsDansLeBonOrdre() throws Exception {
        given(service.assignProjetDetailleToProjet(1L, 7L)).willReturn(exemple());

        mvc.perform(put("/projet-detaille/assign-projet/1/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    private static ProjetDetaille exemple() {
        ProjetDetaille detail = new ProjetDetaille();
        detail.setId(1L);
        detail.setTechnologie("Docker");
        return detail;
    }
}
