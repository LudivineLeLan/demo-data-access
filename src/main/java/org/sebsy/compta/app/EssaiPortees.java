package org.sebsy.compta.app;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;

public class EssaiPortees {
    private record Paire(Fournisseur premier, Fournisseur second) {
    }

    public static void main(String[] args) {
        SessionFactory factory = Jpa.factory();
        try {
            Statistics statistics = factory.getStatistics();
            statistics.clear();

            Paire memeTransaction = factory.callInTransaction(session ->
                    new Paire(
                            session.find(Fournisseur.class, 1L),
                            session.find(Fournisseur.class, 1L)));

            System.out.println("Même référence dans une transaction : "
                    + (memeTransaction.premier() == memeTransaction.second()));
            System.out.println("Requêtes préparées : "
                    + statistics.getPrepareStatementCount());

            Fournisseur premiereTransaction = factory.callInTransaction(
                    session -> session.find(Fournisseur.class, 1L));
            Fournisseur secondeTransaction = factory.callInTransaction(
                    session -> session.find(Fournisseur.class, 1L));

            System.out.println("Même référence entre deux transactions : "
                    + (premiereTransaction == secondeTransaction));
            System.out.println("Égaux entre deux transactions : "
                    + premiereTransaction.equals(secondeTransaction));
        } finally {
            Jpa.close();
        }
    }
}