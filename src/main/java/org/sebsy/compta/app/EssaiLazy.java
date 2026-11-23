package org.sebsy.compta.app;

import org.hibernate.LazyInitializationException;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.infra.Jpa;

public class EssaiLazy {
    public static void main(String[] args) {
        SessionFactory factory = Jpa.factory();
        Statistics stats = factory.getStatistics();

        try {
            factory.callInTransaction(session -> {
                Article article = session.find(Article.class, 1L);

                System.out.println("Type : "
                        + article.getFournisseur().getClass().getName());

                stats.clear();
                System.out.println("ID fournisseur : "
                        + article.getFournisseur().getId());
                System.out.println("Requêtes pour getId() : "
                        + stats.getPrepareStatementCount());

                stats.clear();
                System.out.println("Nom fournisseur : "
                        + article.getFournisseur().getNom());
                System.out.println("Requêtes pour getNom() : "
                        + stats.getPrepareStatementCount());

                return null;
            });

            Article articleDétaché = factory.callInTransaction(
                    session -> session.find(Article.class, 1L));

            try {
                articleDétaché.getFournisseur().getNom();
            } catch (LazyInitializationException e) {
                System.out.println("Exception : " + e.getClass().getName());
                System.out.println("Message : " + e.getMessage());
            }
        } finally {
            Jpa.close();
        }
    }
}