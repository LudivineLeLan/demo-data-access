package org.sebsy.compta.app;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.infra.Jpa;

public class EssaiFetch {
    public static void main(String[] args) {
        var factory = Jpa.factory();
        var stats = factory.getStatistics();

        try {
            stats.clear();
            factory.callInTransaction(session ->
                    session.find(Article.class, 1L));
            System.out.println("find : " + stats.getPrepareStatementCount());

            stats.clear();
            factory.callInTransaction(session ->
                    session.createQuery("select a from Article a", Article.class)
                            .getResultList());
            System.out.println("JPQL : " + stats.getPrepareStatementCount());
        } finally {
            Jpa.close();
        }
    }
}