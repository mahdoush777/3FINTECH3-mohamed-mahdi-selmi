package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.micrometer.metrics.test.autoconfigure.AutoConfigureMetrics;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifie les adresses lues par Kubernetes et Prometheus, avec la vraie configuration de l'application.
 * Seule la base change : H2 en memoire a la place de MySQL.
 */
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureMetrics
@TestPropertySource(
        locations = "file:src/main/resources/application.properties",
        properties = {
                "spring.datasource.url=jdbc:h2:mem:supervision;MODE=MySQL;DB_CLOSE_DELAY=-1",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.show-sql=false"
        })
class SupervisionTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void kubernetesVoitQueLApplicationEstVivanteEtPrete() throws Exception {
        for (String sonde : new String[]{"liveness", "readiness"}) {
            mvc.perform(get("/actuator/health/" + sonde))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }
    }

    @Test
    void prometheusPeutLireLesMesures() throws Exception {
        mvc.perform(get("/entreprise/all")).andExpect(status().isOk());

        mvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("jvm_memory_used_bytes")))
                .andExpect(content().string(containsString("hikaricp_connections_active")))
                .andExpect(content().string(containsString("uri=\"/entreprise/all\"")));
    }

    @Test
    void lesAdressesSensiblesRestentFermees() throws Exception {
        for (String adresse : new String[]{"env", "beans", "heapdump"}) {
            mvc.perform(get("/actuator/" + adresse)).andExpect(status().isNotFound());
        }
    }
}
