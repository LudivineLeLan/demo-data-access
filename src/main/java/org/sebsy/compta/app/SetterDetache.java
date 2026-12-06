package org.sebsy.compta.app;

import org.sebsy.compta.dao.jpa.FournisseurDaoJpa;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;

public class SetterDetache {
    public static void main(String[] args) {
        try {
            FournisseurDaoJpa dao = new FournisseurDaoJpa();
            String nomOrigine = dao.parId(3).orElseThrow().getNom();

            Fournisseur detache = dao.parId(3).orElseThrow();
            detache.setNom("Nom détaché ignoré");
            System.out.println("relire détaché: " + dao.parId(3).orElseThrow().getNom());

            Jpa.factory().runInTransaction(session -> {
                Fournisseur managed = session.find(Fournisseur.class, 3L);
                managed.setNom("Nom corrigé dans la transaction");
            });
            System.out.println("correction transaction: " + dao.parId(3).orElseThrow().getNom());

            Jpa.factory().callInTransaction(session -> {
                Fournisseur parMerge = dao.parId(3).orElseThrow();
                parMerge.setNom("Nom corrigé par merge");
                session.merge(parMerge);
                return null;
            });
            System.out.println("correction merge: " + dao.parId(3).orElseThrow().getNom());

            Jpa.factory().runInTransaction(session -> {
                Fournisseur origine = session.find(Fournisseur.class, 3L);
                origine.setNom(nomOrigine);
            });
        } finally {
            Jpa.close();
        }
    }
}

