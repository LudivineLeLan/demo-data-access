package org.sebsy.compta.app;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.infra.Jpa;

import java.math.BigDecimal;

public class DirtyCheckingBigDecimal {
    public static void main(String[] args) {
        try {
            for (String valeur : new String[]{"74.990", "74.99000", "75.00"}) {
                var stats = Jpa.statistiques();
                stats.clear();
                Jpa.factory().runInTransaction(session -> {
                    Article article = session.find(Article.class, 1L);
                    article.setPrix(new BigDecimal(valeur));
                });
                System.out.println(valeur + " -> " + stats.getEntityUpdateCount() + " UPDATE");
            }
            Jpa.factory().runInTransaction(session ->
                    session.find(Article.class, 1L).setPrix(new BigDecimal("74.99"))
            );
        } finally {
            Jpa.close();
        }
    }
}

