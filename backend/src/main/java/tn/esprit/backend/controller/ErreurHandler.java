package tn.esprit.backend.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Transforme les refus de la base en reponse claire, au lieu d'une erreur 500. */
@RestControllerAdvice
public class ErreurHandler {

    /** Exemple : supprimer une entreprise qui a encore des equipes. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail elementEncoreUtilise() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Action refusée : cet élément est encore utilisé. Modifiez ou supprimez d'abord les éléments qui y sont liés.");
    }
}
