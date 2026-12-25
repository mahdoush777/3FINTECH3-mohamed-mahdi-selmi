package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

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

@WebMvcTest(EntrepriseController.class)
class EntrepriseControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private IEntrepriseService service;

    @Test
    void allRenvoieLaListe() throws Exception {
        given(service.getAllEntreprises()).willReturn(List.of(exemple()));

        mvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("Esprit"));
    }

    @Test
    void getRenvoieUnElement() throws Exception {
        given(service.getEntrepriseById(1L)).willReturn(exemple());

        mvc.perform(get("/entreprise/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Esprit"));
    }

    @Test
    void addTransmetLeJsonAuService() throws Exception {
        given(service.addEntreprise(any(Entreprise.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Esprit\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Esprit"));
    }

    @Test
    void updateTransmetLeJsonAuService() throws Exception {
        given(service.updateEntreprise(any(Entreprise.class))).willAnswer(appel -> appel.getArgument(0));

        mvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Modifie\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Modifie"));
    }

    @Test
    void deleteAppelleLeService() throws Exception {
        mvc.perform(delete("/entreprise/delete/1")).andExpect(status().isOk());

        verify(service).deleteEntreprise(1L);
    }

    private static Entreprise exemple() {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(1L);
        entreprise.setNom("Esprit");
        return entreprise;
    }
}
