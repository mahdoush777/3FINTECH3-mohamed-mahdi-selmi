package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Supprimer un element encore utilise : la base refuse, et l'utilisateur doit savoir pourquoi. */
@SpringBootTest
@AutoConfigureMockMvc
class SuppressionTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EntrepriseRepository entreprises;

    @Autowired
    private EquipeRepository equipes;

    @Autowired
    private ProjetRepository projets;

    @Autowired
    private ProjetDetailleRepository details;

    @Test
    void uneEntrepriseQuiADesEquipesEstGardeeAvecUnMessage() throws Exception {
        Entreprise entreprise = entreprises.save(new Entreprise());
        Equipe equipe = new Equipe();
        equipe.setEntreprise(entreprise);
        equipes.save(equipe);

        mvc.perform(delete("/entreprise/delete/" + entreprise.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("encore utilisé")));
        assertThat(entreprises.existsById(entreprise.getId())).isTrue();

        equipes.delete(equipe);
        mvc.perform(delete("/entreprise/delete/" + entreprise.getId())).andExpect(status().isOk());
        assertThat(entreprises.existsById(entreprise.getId())).isFalse();
    }

    @Test
    void unProjetQuiADesDetailsEstGardeAvecUnMessage() throws Exception {
        Projet projet = projets.save(new Projet());
        ProjetDetaille detail = new ProjetDetaille();
        detail.setProjet(projet);
        details.save(detail);

        mvc.perform(delete("/projet/delete/" + projet.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("encore utilisé")));
        assertThat(projets.existsById(projet.getId())).isTrue();

        details.delete(detail);
        mvc.perform(delete("/projet/delete/" + projet.getId())).andExpect(status().isOk());
        assertThat(projets.existsById(projet.getId())).isFalse();
    }
}
