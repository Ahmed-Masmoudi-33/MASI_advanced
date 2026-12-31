package tn.iit.gestionstages.presentation.rest.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.iit.gestionstages.application.dto.response.ErreurResponse;

/** Ne change pas le traitement des erreurs des futurs contrôleurs SSR. */
@RestControllerAdvice(basePackages = "tn.iit.gestionstages.presentation.rest.controllers")
public class GestionErreursRest {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurResponse> validation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(error.getField(),
                        error.getDefaultMessage() == null ? "Valeur invalide." : error.getDefaultMessage()));
        return reponse(HttpStatus.BAD_REQUEST, "Vérifiez les champs du formulaire.", errors);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurResponse> accesRefuse(AccessDeniedException exception) {
        return reponse(HttpStatus.FORBIDDEN, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErreurResponse> introuvable(EntityNotFoundException exception) {
        return reponse(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErreurResponse> argumentInvalide(IllegalArgumentException exception) {
        return reponse(HttpStatus.BAD_REQUEST, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErreurResponse> conflitMetier(IllegalStateException exception) {
        return reponse(HttpStatus.CONFLICT, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurResponse> integrite() {
        return reponse(HttpStatus.CONFLICT,
                "Opération impossible : la ressource est déjà utilisée ou viole une contrainte d'intégrité.",
                Map.of());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErreurResponse> formatInvalide() {
        return reponse(HttpStatus.BAD_REQUEST, "Format JSON ou paramètre de requête invalide.", Map.of());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErreurResponse> contrainte() {
        return reponse(HttpStatus.BAD_REQUEST, "Une contrainte de validation n'est pas respectée.", Map.of());
    }

    private ResponseEntity<ErreurResponse> reponse(HttpStatus statut, String message,
                                                    Map<String, String> champs) {
        return ResponseEntity.status(statut)
                .body(new ErreurResponse(statut.value(), statut.name(), message, champs));
    }
}
