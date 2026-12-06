package org.sebsy.compta.app;

import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;

public class PersistOuMerge {
    public static void main(String[] args) {
        try {
            Fournisseur premier = Jpa.factory().callInTransaction(session -> {
                Fournisseur f = new Fournisseur("TP07 Persist neuf", Adresse.ville("Nantes"));
                session.persist(f);
                return f;
            });

            Fournisseur mergeNeuf = new Fournisseur("TP07 Merge neuf", Adresse.ville("Nantes"));
            Fournisseur mergeResult = Jpa.factory().callInTransaction(session -> session.merge(mergeNeuf));
            System.out.println("merge neuf - argument id=" + mergeNeuf.getId() + " retourne=" + mergeResult.getId());
            System.out.println("merge neuf - même objet=" + (mergeNeuf == mergeResult));

            try {
                Jpa.factory().runInTransaction(session -> session.persist(premier));
            } catch (RuntimeException e) {
                System.out.println("persist détaché: " + e.getClass().getName() + " - " + e.getMessage());
            }

            premier.setNom("TP07 Merge détaché renommé");
            Jpa.factory().runInTransaction(session -> session.merge(premier));

            Jpa.factory().runInTransaction(session -> {
                Fournisseur f = session.find(Fournisseur.class, premier.getId());
                if (f != null) session.remove(f);
                Fournisseur m = session.find(Fournisseur.class, mergeResult.getId());
                if (m != null) session.remove(m);
            });
        } finally {
            Jpa.close();
        }
    }
}
