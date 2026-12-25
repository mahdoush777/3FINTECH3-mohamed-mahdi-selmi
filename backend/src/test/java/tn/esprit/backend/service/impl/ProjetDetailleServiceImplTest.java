package tn.esprit.backend.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(ProjetDetailleServiceImpl.class)
class ProjetDetailleServiceImplTest {

    @Autowired
    private IProjetDetailleService projetDetailleService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void addProjetDetailleGardeTousLesChamps() {
        ProjetDetaille ajoute = projetDetailleService.addProjetDetaille(detail("Docker"));
        viderLeCache();

        ProjetDetaille relu = projetDetailleService.getProjetDetailleById(ajoute.getId());

        assertThat(relu.getTechnologie()).isEqualTo("Docker");
        assertThat(relu.getCoutProvisoire()).isEqualTo(1500.5);
        assertThat(relu.getDateDebut()).isEqualTo(LocalDate.of(2026, 1, 15));
    }

    @Test
    void updatePuisDeleteProjetDetaille() {
        ProjetDetaille detail = projetDetailleService.addProjetDetaille(detail("Docker"));
        detail.setTechnologie("Kubernetes");
        projetDetailleService.updateProjetDetaille(detail);
        viderLeCache();
        assertThat(projetDetailleService.getAllProjetsDetailles())
                .extracting(ProjetDetaille::getTechnologie)
                .containsExactly("Kubernetes");

        projetDetailleService.deleteProjetDetaille(detail.getId());
        viderLeCache();
        assertThat(projetDetailleService.getAllProjetsDetailles()).isEmpty();
    }

    @Test
    void assignProjetDetailleToProjetLeRendTrouvableParProjet() {
        Projet projet = new Projet();
        projet.setSujet("Jenkins");
        entityManager.persist(projet);
        ProjetDetaille affecte = projetDetailleService.addProjetDetaille(detail("Docker"));
        projetDetailleService.addProjetDetaille(detail("Non affecte"));
        viderLeCache();

        projetDetailleService.assignProjetDetailleToProjet(affecte.getId(), projet.getId());
        viderLeCache();

        assertThat(projetDetailleService.getProjetDetaillesByProjet(projet.getId()))
                .extracting(ProjetDetaille::getTechnologie)
                .containsExactly("Docker");
    }

    @Test
    void addProjetDetailleEnregistreLeProjetChoisi() {
        Projet projet = new Projet();
        projet.setSujet("Jenkins");
        entityManager.persist(projet);
        viderLeCache();

        // Comme le formulaire : le projet est designe seulement par son id
        Projet choisi = new Projet();
        choisi.setId(projet.getId());
        ProjetDetaille detail = detail("Docker");
        detail.setProjet(choisi);
        Long id = projetDetailleService.addProjetDetaille(detail).getId();
        viderLeCache();

        assertThat(projetDetailleService.getProjetDetailleById(id).getProjet().getSujet()).isEqualTo("Jenkins");
    }

    private static ProjetDetaille detail(String technologie) {
        ProjetDetaille detail = new ProjetDetaille();
        detail.setDescription("Description");
        detail.setTechnologie(technologie);
        detail.setCoutProvisoire(1500.5);
        detail.setDateDebut(LocalDate.of(2026, 1, 15));
        return detail;
    }

    private void viderLeCache() {
        entityManager.flush();
        entityManager.clear();
    }
}
