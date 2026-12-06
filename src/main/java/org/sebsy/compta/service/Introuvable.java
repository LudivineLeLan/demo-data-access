package org.sebsy.compta.service;

public class Introuvable extends RuntimeException {
    public Introuvable(String message) {
        super(message);
    }
}

