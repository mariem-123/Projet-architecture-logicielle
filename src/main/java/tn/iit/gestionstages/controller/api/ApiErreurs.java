package tn.iit.gestionstages.controller.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import tn.iit.gestionstages.controller.web.support.RessourceIntrouvableException;
import tn.iit.gestionstages.provider.OperationImpossibleException;

/** Transforme les erreurs de l'API en réponses JSON homogènes (format ProblemDetail, RFC 9457). */
@RestControllerAdvice(basePackageClasses = ApiErreurs.class)
public class ApiErreurs extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ApiErreurs.class);

    /** 400 : la propriété « erreurs » donne un message pour chaque champ refusé. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders entetes, HttpStatusCode statut, WebRequest requete) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(erreur -> erreurs.putIfAbsent(erreur.getField(), erreur.getDefaultMessage()));
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(statut, "Des champs ne sont pas valides.");
        detail.setProperty("erreurs", erreurs);
        return ResponseEntity.status(statut).body(detail);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
            HttpHeaders entetes, HttpStatusCode statut, WebRequest requete) {
        return ResponseEntity.status(statut).body(ProblemDetail.forStatusAndDetail(statut,
                "Le contenu JSON est illisible ou contient une valeur inconnue."));
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    ProblemDetail introuvable(RessourceIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail interdit(AccessDeniedException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Action non autorisée.");
    }

    @ExceptionHandler(OperationImpossibleException.class)
    ProblemDetail refuse(OperationImpossibleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflit(DataIntegrityViolationException e) {
        LOG.warn("Contrainte de base refusée", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Cette opération entre en conflit avec des données existantes.");
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail inattendue(Exception e) {
        LOG.error("Erreur inattendue dans l'API", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur est survenue.");
    }
}
