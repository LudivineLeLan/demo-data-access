package org.sebsy.compta;

import org.sebsy.compta.dao.jpa.ArticleDaoJpa;
import org.sebsy.compta.infra.Jpa;

public class TestTableauDeBord {

    public static void main(String[] args) {
        try {
            Jpa.statistiques().clear();

            ArticleDaoJpa dao = new ArticleDaoJpa();

            var resultats = dao.tableauDeBord();

            resultats.forEach(System.out::println);

            System.out.println(
                    "Nombre de requêtes : "
                            + Jpa.statistiques().getPrepareStatementCount()
            );
        } finally {
            Jpa.close();
        }
    }
}