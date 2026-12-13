package org.sebsy.compta.service;

public class Conflit extends RuntimeException {
    public Conflit(String message) {
        super(message);
    }
}

