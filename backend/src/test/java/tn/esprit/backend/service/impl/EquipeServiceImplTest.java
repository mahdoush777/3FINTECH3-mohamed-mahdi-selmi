package tn.esprit.backend.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IEquipeService;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(EquipeServiceImpl.class)
class EquipeServiceImplTest {

    @Autowired
    private IEquipeService equipeService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void addPuisUpdateEquipe() {
        Equipe equipe = equipeService.addEquipe(equipe("DevOps", "CI"));
        equipe.setSpecialite("CI/CD");

        equipeService.updateEquipe(equipe);
        viderLeCache();

        assertThat(equipeService.getEquipeById(equipe.getId()).getSpecialite()).isEqualTo("CI/CD");
        assertThat(equipeService.getAllEquipes()).hasSize(1);
    }

    @Test
    void deleteEquipeLaRetire() {
        Equipe equipe = equipeService.addEquipe(equipe("DevOps", "CI"));

        equipeService.deleteEquipe(equipe.getId());
        viderLeCache();

        assertThat(equipeService.getAllEquipes()).isEmpty();
    }

    @Test
    void assignEquipeToEntrepriseLaRendTrouvableParEntreprise() {
        Entreprise esprit = entreprise("Esprit");
        Entreprise autre = entreprise("Autre");
        Equipe equipe = equipeService.addEquipe(equipe("DevOps", "CI"));
        viderLeCache();

        equipeService.assignEquipeToEntreprise(equipe.getId(), esprit.getId());
        viderLeCache();

        assertThat(equipeService.getEquipesByEntreprise(esprit.getId()))
                .extracting(Equipe::getNom)
                .containsExactly("DevOps");
        assertThat(equipeService.getEquipesByEntreprise(autre.getId())).isEmpty();
    }

    @Test
    void assignEquipeToProjetGardeLesProjetsDejaAffectes() {
        Projet premier = projet("Jenkins");
        Projet second = projet("Grafana");
        Equipe equipe = equipeService.addEquipe(equipe("DevOps", "CI"));
        viderLeCache();

        equipeService.assignEquipeToProjet(equipe.getId(), premier.getId());
        viderLeCache();
        equipeService.assignEquipeToProjet(equipe.getId(), second.getId());
        viderLeCache();

        assertThat(equipeService.getEquipeById(equipe.getId()).getProjets())
                .extracting(Projet::getSujet)
                .containsExactlyInAnyOrder("Jenkins", "Grafana");
    }

    @Test
    void updateEquipeGardeLesProjetsAffectes() {
        Projet projet = projet("Jenkins");
        Equipe enBase = equipeService.addEquipe(equipe("DevOps", "CI"));
        equipeService.assignEquipeToProjet(enBase.getId(), projet.getId());
        viderLeCache();

        // Le formulaire envoie l'equipe sans ses projets
        Equipe formulaire = equipe("DevOps 2", "CI/CD");
        formulaire.setId(enBase.getId());
        equipeService.updateEquipe(formulaire);
        viderLeCache();

        Equipe relue = equipeService.getEquipeById(enBase.getId());
        assertThat(relue.getNom()).isEqualTo("DevOps 2");
        assertThat(relue.getProjets()).extracting(Projet::getSujet).containsExactly("Jenkins");
    }

    @Test
    void updateSansIdNeRecuperePasLesProjetsDesAutres() {
        projet("Sans equipe");

        Equipe creee = equipeService.updateEquipe(equipe("Nouvelle", "CI"));
        viderLeCache();

        assertThat(equipeService.getEquipeById(creee.getId()).getProjets()).isEmpty();
    }

    private static Equipe equipe(String nom, String specialite) {
        Equipe equipe = new Equipe();
        equipe.setNom(nom);
        equipe.setSpecialite(specialite);
        return equipe;
    }

    private Entreprise entreprise(String nom) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(nom);
        entityManager.persist(entreprise);
        return entreprise;
    }

    private Projet projet(String sujet) {
        Projet projet = new Projet();
        projet.setSujet(sujet);
        entityManager.persist(projet);
        return projet;
    }

    private void viderLeCache() {
        entityManager.flush();
        entityManager.clear();
    }
}
