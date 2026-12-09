package org.sebsy.compta.app;

import org.sebsy.compta.dao.jpa.ArticleDaoJpa;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.infra.Jpa;

import java.math.BigDecimal;

public class MesureCreer {

    public static void main(String[] args) {
        ArticleDaoJpa dao = new ArticleDaoJpa();

        try {
            // Reset Hibernate statistics before the test
            Jpa.statistiques().clear();

            dao.creer(
                    new Article("Z02", new BigDecimal("9.99"), "Article de test", true),
                    1L
            );

            System.out.println(
                    "Requêtes envoyées : "
                            + Jpa.statistiques().getPrepareStatementCount()
            );

        } finally {
            Jpa.close();
        }
    }
}