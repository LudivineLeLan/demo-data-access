package org.sebsy.compta.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class Conflit extends RuntimeException {
    public Conflit(String message) {
        super(message);
    }
}

