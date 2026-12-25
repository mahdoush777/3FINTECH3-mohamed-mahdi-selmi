package tn.esprit.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.controller.EntrepriseController;
import tn.esprit.backend.service.IEntrepriseService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EntrepriseController.class)
class CorsConfigTest {

    private static final String ANGULAR = "http://localhost:4200";
    private static final String INCONNU = "http://site-inconnu.example";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private IEntrepriseService service;

    @Test
    void angularPeutAppelerLApi() throws Exception {
        mvc.perform(get("/entreprise/all").header(HttpHeaders.ORIGIN, ANGULAR))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ANGULAR));
    }

    @Test
    void angularPeutModifierEtSupprimer() throws Exception {
        for (String methode : new String[]{"POST", "PUT", "DELETE"}) {
            mvc.perform(options("/entreprise/all")
                            .header(HttpHeaders.ORIGIN, ANGULAR)
                            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, methode)
                            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ANGULAR));
        }
    }

    @Test
    void unSiteInconnuEstRefuse() throws Exception {
        mvc.perform(get("/entreprise/all").header(HttpHeaders.ORIGIN, INCONNU))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void sansOrigineLaRequetePasse() throws Exception {
        mvc.perform(get("/entreprise/all")).andExpect(status().isOk());
    }
}
