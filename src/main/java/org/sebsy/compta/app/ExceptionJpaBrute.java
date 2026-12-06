package org.sebsy.compta.app;

import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;

public class ExceptionJpaBrute {
    public static void main(String[] args) {
        try {
            Jpa.factory().runInTransaction(session -> {
                Fournisseur fournisseur = session.find(Fournisseur.class, 1L);
                session.remove(fournisseur);
            });
        } catch (RuntimeException e) {
            System.out.println(e.getClass().getName());
            System.out.println(e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Caused by: " + e.getCause().getClass().getName());
                System.out.println(e.getCause().getMessage());
            }
        } finally {
            Jpa.close();
        }
    }
}

