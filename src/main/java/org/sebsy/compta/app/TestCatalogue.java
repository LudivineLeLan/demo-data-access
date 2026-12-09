package org.sebsy.compta;

import org.sebsy.compta.dao.jpa.ArticleDaoJpa;
import org.sebsy.compta.infra.Jpa;

public class TestCatalogue {

    public static void main(String[] args) {
        try {
            Jpa.statistiques().clear();

            ArticleDaoJpa dao = new ArticleDaoJpa();

            var articles = dao.catalogue(0, 4);

            articles.forEach(System.out::println);

            System.out.println(
                    "Nombre de requêtes : "
                            + Jpa.statistiques().getPrepareStatementCount()
            );
        } finally {
            Jpa.close();
        }
    }
}