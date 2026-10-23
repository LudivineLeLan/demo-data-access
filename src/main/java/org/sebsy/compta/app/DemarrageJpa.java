package org.sebsy.compta.app;

import org.hibernate.SessionFactory;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;

public class DemarrageJpa {
public static void main(String[] args) {
    SessionFactory factory = Jpa.factory();
    try {
        System.out.println(factory.getClass().getName());
        factory.callInTransaction(session ->{
            Fournisseur fournisseur = session.find(Fournisseur.class, 4L);
            System.out.println(fournisseur);
            System.out.println(fournisseur.getAdresse().estComplete());
            return null;
    });
} finally {
    Jpa.close();
}
}
}
