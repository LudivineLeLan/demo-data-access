
package org.sebsy.compta;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Bon;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApprofondissementTest {

    @BeforeEach
    void setUp() {
        Jpa.statistiques().clear();
    }

    /**
     * Question 2 : navigation vers l'identifiant du fournisseur.
     * Le fournisseur est identifié directement depuis la table article.
     */
    @Test
    void articlesParIdFournisseur() {

        List<Article> articles = Jpa.factory().callInTransaction(session ->
                session.createQuery(
                        """
                        select a
                        from Article a
                        where a.fournisseur.id = (
                            select min(f.id)
                            from Fournisseur f
                        )
                        """,
                        Article.class
                ).getResultList()
        );

        System.out.println("Articles du premier fournisseur : " + articles.size());
        System.out.println(
                "Nombre de requêtes SQL : "
                        + Jpa.statistiques().getPrepareStatementCount()
        );

        assertThat(articles).isNotEmpty();
    }

    /**
     * Question 2 : navigation vers la ville du fournisseur.
     * L'adresse est une donnée intégrée à la table fournisseur.
     */
    @Test
    void articlesLille() {

        List<Article> articles = Jpa.factory().callInTransaction(session ->
                session.createQuery(
                                """
                                select a
                                from Article a
                                where a.fournisseur.adresse.ville = :ville
                                """,
                                Article.class
                        )
                        .setParameter("ville", "Lille")
                        .getResultList()
        );

        System.out.println("Articles de fournisseurs situés à Lille : " + articles.size());
        System.out.println(
                "Nombre de requêtes SQL : "
                        + Jpa.statistiques().getPrepareStatementCount()
        );

        assertThat(articles).isNotNull();
    }

    /**
     * Question 3 : fournisseurs qui ne possèdent aucun article.
     * IS EMPTY permet de tester une collection sans écrire de JOIN.
     */
    @Test
    void fournisseursSansArticle() {

        List<Fournisseur> fournisseurs = Jpa.factory().callInTransaction(session ->
                session.createQuery(
                        """
                        select f
                        from Fournisseur f
                        where f.articles is empty
                        """,
                        Fournisseur.class
                ).getResultList()
        );

        System.out.println("Fournisseurs sans article : " + fournisseurs);

        assertThat(fournisseurs).hasSize(1);
    }

    /**
     * Question 5 : navigation incorrecte dans une collection.
     * On tente d'accéder directement à quantite depuis la collection lignes.
     * Hibernate doit refuser cette requête.
     */
    @Test
    void navigationException() {

        assertThatThrownBy(() ->
                Jpa.factory().callInTransaction(session ->
                        session.createQuery(
                                """
                                select b
                                from Bon b
                                where b.lignes.quantite > 10
                                """,
                                Bon.class
                        ).getResultList()
                )
        )
                .isInstanceOf(RuntimeException.class)
                .satisfies(exception -> {
                    System.out.println("Type de l'exception : "
                            + exception.getClass().getName());
                    System.out.println("Message : "
                            + exception.getMessage());
                });
    }
}
