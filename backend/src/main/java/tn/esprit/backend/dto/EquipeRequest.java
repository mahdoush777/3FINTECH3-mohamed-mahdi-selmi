package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;

/** Champs qu'un client a le droit d'envoyer pour creer ou modifier une equipe. */
public record EquipeRequest(Long id, String nom, String specialite, EntrepriseRef entreprise) {

    /** L'entreprise est seulement designee par son id : ses autres champs sont ignores. */
    public record EntrepriseRef(Long id) {
    }

    public Equipe toEntity() {
        Equipe equipe = new Equipe();
        equipe.setId(id);
        equipe.setNom(nom);
        equipe.setSpecialite(specialite);
        if (entreprise != null && entreprise.id() != null) {
            Entreprise reference = new Entreprise();
            reference.setId(entreprise.id());
            equipe.setEntreprise(reference);
        }
        return equipe;
    }
}
