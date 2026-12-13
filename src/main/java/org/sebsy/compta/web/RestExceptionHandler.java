package org.sebsy.compta.web;

import org.sebsy.compta.service.Conflit;
import org.sebsy.compta.service.Introuvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(Introuvable.class)
    public ProblemDetail gererIntrouvable(Introuvable exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    @ExceptionHandler(Conflit.class)
    public ProblemDetail gererConflit(Conflit exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail gererValidation(MethodArgumentNotValidException exception) {

        Map<String, String> champs = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (messageExistant, nouveauMessage) -> messageExistant
                ));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Erreur de validation"
        );

        problem.setProperty("champs", champs);

        return problem;
    }
    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail gererProprieteInconnue(PropertyReferenceException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail gererViolationIntegrite(DataIntegrityViolationException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Le numéro de bon est déjà utilisé. Veuillez réessayer."
        );
    }
}