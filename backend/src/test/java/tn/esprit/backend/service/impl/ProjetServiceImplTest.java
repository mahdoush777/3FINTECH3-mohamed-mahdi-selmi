package tn.esprit.backend.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(ProjetServiceImpl.class)
class ProjetServiceImplTest {

    @Autowired
    private IProjetService projetService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void addProjetEnregistreEtDonneUnId() {
        Projet ajoute = projetService.addProjet(projet("Pipeline Jenkins"));
        viderLeCache();

        assertThat(projetService.getProjetById(ajoute.getId()).getSujet()).isEqualTo("Pipeline Jenkins");
    }

    @Test
    void updateProjetModifieSansCreerDeDoublon() {
        Projet ajoute = projetService.addProjet(projet("Ancien sujet"));
        ajoute.setSujet("Nouveau sujet");

        projetService.updateProjet(ajoute);
        viderLeCache();

        assertThat(projetService.getAllProjets())
                .singleElement()
                .extracting(Projet::getSujet)
                .isEqualTo("Nouveau sujet");
    }

    @Test
    void deleteProjetLeRetire() {
        Projet ajoute = projetService.addProjet(projet("A supprimer"));

        projetService.deleteProjet(ajoute.getId());
        viderLeCache();

        assertThat(projetService.getAllProjets()).isEmpty();
    }

    @Test
    void getProjetByIdRenvoieNullSilNexistePas() {
        assertThat(projetService.getProjetById(999L)).isNull();
    }

    private static Projet projet(String sujet) {
        Projet projet = new Projet();
        projet.setSujet(sujet);
        return projet;
    }

    private void viderLeCache() {
        entityManager.flush();
        entityManager.clear();
    }
}
