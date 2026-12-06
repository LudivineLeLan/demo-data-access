package org.sebsy.compta.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class Introuvable extends RuntimeException {
    public Introuvable(String message) {
        super(message);
    }
}