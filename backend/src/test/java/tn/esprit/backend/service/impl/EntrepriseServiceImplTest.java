package tn.esprit.backend.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(EntrepriseServiceImpl.class)
class EntrepriseServiceImplTest {

    @Autowired
    private IEntrepriseService entrepriseService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void addEntrepriseEnregistreEtDonneUnId() {
        Entreprise ajoutee = entrepriseService.addEntreprise(entreprise("Esprit", "Ariana"));
        viderLeCache();

        Entreprise relue = entrepriseService.getEntrepriseById(ajoutee.getId());

        assertThat(relue.getNom()).isEqualTo("Esprit");
        assertThat(relue.getAdresse()).isEqualTo("Ariana");
    }

    @Test
    void updateEntrepriseModifieSansCreerDeDoublon() {
        Entreprise ajoutee = entrepriseService.addEntreprise(entreprise("Esprit", "Ariana"));
        ajoutee.setAdresse("Tunis");

        entrepriseService.updateEntreprise(ajoutee);
        viderLeCache();

        assertThat(entrepriseService.getAllEntreprises())
                .singleElement()
                .extracting(Entreprise::getAdresse)
                .isEqualTo("Tunis");
    }

    @Test
    void deleteEntrepriseLaRetire() {
        Entreprise ajoutee = entrepriseService.addEntreprise(entreprise("Esprit", "Ariana"));

        entrepriseService.deleteEntreprise(ajoutee.getId());
        viderLeCache();

        assertThat(entrepriseService.getAllEntreprises()).isEmpty();
    }

    @Test
    void getEntrepriseByIdRenvoieNullSiElleNexistePas() {
        assertThat(entrepriseService.getEntrepriseById(999L)).isNull();
    }

    private static Entreprise entreprise(String nom, String adresse) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(nom);
        entreprise.setAdresse(adresse);
        return entreprise;
    }

    /** Force la relecture depuis la base au lieu de la memoire d'Hibernate. */
    private void viderLeCache() {
        entityManager.flush();
        entityManager.clear();
    }
}
