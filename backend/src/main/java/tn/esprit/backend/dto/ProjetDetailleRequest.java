package tn.esprit.backend.dto;

import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

/** Champs qu'un client a le droit d'envoyer pour creer ou modifier le detail d'un projet. */
public record ProjetDetailleRequest(Long id, String description, String technologie,
                                    Double coutProvisoire, LocalDate dateDebut) {

    public ProjetDetaille toEntity() {
        ProjetDetaille detail = new ProjetDetaille();
        detail.setId(id);
        detail.setDescription(description);
        detail.setTechnologie(technologie);
        detail.setCoutProvisoire(coutProvisoire);
        detail.setDateDebut(dateDebut);
        return detail;
    }
}
