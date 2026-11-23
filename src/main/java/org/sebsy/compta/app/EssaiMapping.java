package org.sebsy.compta.app;
import org.sebsy.compta.domain.Bon;
import org.hibernate.SessionFactory;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Statut;
import org.sebsy.compta.infra.Jpa;
import java.math.BigDecimal;
import java.sql.SQLException;

public class EssaiMapping {
    public static void main(String[] args) {
        SessionFactory factory = Jpa.factory();
        try {
            System.out.println("Ordinal de LIVRE : " + Statut.LIVRE.ordinal());            Article article = factory.callInTransaction(
                    session -> session.find(Article.class, 1L));
            System.out.println("Prix TTC de l'article 1 : " + article.getPrixTtc());

            factory.callInTransaction(session -> {
                session.createQuery("from Bon b order by b.numero", Bon.class)
                        .getResultList()
                        .forEach(bon -> System.out.println(bon.getNumero()));
                return null;
            });

            try {
                factory.callInTransaction(session -> {
                    session.persist(new Article(
                            "TEST-MAPPING",
                            new BigDecimal("10.00"),
                            "Article de test",
                            true));
                    return null;
                });
            } catch (RuntimeException e) {
                SQLException sqlException = findSqlException(e);
                if (sqlException == null) {
                    throw e;
                }
                System.err.println(sqlException.getMessage());
            }
        } finally {
            Jpa.close();
        }
    }

    private static SQLException findSqlException(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException) {
                return sqlException;
            }
        }
        return null;
    }
}
