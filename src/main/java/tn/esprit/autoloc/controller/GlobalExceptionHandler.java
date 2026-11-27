package tn.esprit.autoloc.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.esprit.autoloc.exception.RessourceIntrouvableException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String CHAMP_ERREUR = "error";
    private static final String CHAMP_DETAILS = "details";

    // 404 : l'identifiant demande n'existe pas
    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<Map<String, Object>> handleRessourceIntrouvable(RessourceIntrouvableException ex) {
        return reponse(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    // 400 : requete invalide ou regle metier violee (ex. tarif negatif)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return reponse(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    // 400 : violation des contraintes de validation des DTO d'entree (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> champsInvalides = new LinkedHashMap<>();
        for (FieldError erreur : ex.getBindingResult().getFieldErrors()) {
            champsInvalides.put(erreur.getField(), erreur.getDefaultMessage());
        }
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put(CHAMP_ERREUR, "Donnees invalides");
        corps.put(CHAMP_DETAILS, champsInvalides);
        return new ResponseEntity<>(corps, HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<Map<String, Object>> reponse(String message, HttpStatus status) {
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put(CHAMP_ERREUR, message);
        return new ResponseEntity<>(errorResponse, status);
    }
}
