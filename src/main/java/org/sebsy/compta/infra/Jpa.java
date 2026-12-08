package org.sebsy.compta.infra;

import org.hibernate.SessionFactory;
import org.hibernate.jpa.HibernatePersistenceConfiguration;
import org.hibernate.tool.schema.Action;
import org.hibernate.stat.Statistics;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.domain.Bon;
import org.sebsy.compta.domain.Ligne;

public final class Jpa {

    private static final SessionFactory FACTORY =
            new HibernatePersistenceConfiguration("compta")
                    .managedClasses(Fournisseur.class, Article.class, Bon.class, Ligne.class)
                    .jdbcUrl(Env.required("DB_URL"))
                    .jdbcCredentials(
                            Env.required("DB_USER"),
                            Env.required("DB_PASSWORD"))
                    .jdbcPoolSize(10)
                    .schemaToolingAction(Action.VALIDATE)
                    .property("hibernate.generate_statistics", true)
                    .createEntityManagerFactory()
                    .unwrap(SessionFactory.class);

    private Jpa() {
    }

    public static SessionFactory factory() {
        return FACTORY;
    }

    public static void close() {
        FACTORY.close();
    }

    public static Statistics statistiques() {
        return FACTORY.getStatistics();
    }
}