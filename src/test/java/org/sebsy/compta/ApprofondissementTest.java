
package org.sebsy.compta;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Bon;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;
import org.sebsy.compta.dao.jpa.ArticleDaoJpa;
import org.sebsy.compta.dto.ArticleVue;
import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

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

    @Test
    void ProjectionsEtChargement() {

        ArticleDaoJpa dao = new ArticleDaoJpa();

        // A : lecture avec projection DTO
        Jpa.statistiques().clear();

        List<ArticleVue> articlesDto = dao.catalogue(0, 10);

        long requetesProjection =
                Jpa.statistiques().getPrepareStatementCount();

        System.out.println("Projection DTO : " + articlesDto.size() + " articles");
        System.out.println("Requêtes SQL avec projection : " + requetesProjection);

        // B : lecture des entités et accès aux fournisseurs
        Jpa.statistiques().clear();

        List<String> nomsFournisseurs = Jpa.factory().callInTransaction(session -> {

            List<Article> articles = session.createQuery(
                            """
                            select a
                            from Article a
                            where a.actif = true
                            order by a.ref
                            """,
                            Article.class
                    )
                    .setMaxResults(10)
                    .getResultList();

            return articles.stream()
                    .map(article -> article.getFournisseur().getNom())
                    .toList();
        });

        long requetesEntites =
                Jpa.statistiques().getPrepareStatementCount();

        System.out.println("Entités : " + nomsFournisseurs.size() + " articles");
        System.out.println("Noms des fournisseurs : " + nomsFournisseurs);
        System.out.println("Requêtes SQL avec entités : " + requetesEntites);
    }

    @Test
    void miseAJourEtPersistance() {

        // Sauvegarde des prix d'origine de tous les articles.
        Map<Long, BigDecimal> prixOrigine = Jpa.factory().callInTransaction(session ->
                session.createQuery(
                                "select a.id, a.prix from Article a",
                                Object[].class
                        ).getResultList().stream()
                        .collect(Collectors.toMap(
                                ligne -> (Long) ligne[0],
                                ligne -> (BigDecimal) ligne[1]
                        ))
        );

        // Sauvegarde de la désignation de l'article 1.
        String designationOrigine = Jpa.factory().callInTransaction(session -> {
            Article article = session.find(Article.class, 1L);
            return article.getDesignation();
        });

        try {
            // Les trois opérations demandées dans une seule transaction.
            Jpa.factory().callInTransaction(session -> {

                // 1. Charger l'article 1.
                Article article = session.find(Article.class, 1L);

                System.out.println("Prix initial en mémoire : " + article.getPrix());

                // 2. Mise à jour en masse de tous les articles Perceuse.
                int nombreModifie = session.createQuery(
                        """
                        update Article a
                        set a.prix = a.prix * 0.75
                        where a.designation like '%Perceuse%'
                        """
                ).executeUpdate();

                System.out.println("Articles modifiés en base : " + nombreModifie);

                // Le prix en mémoire n'a pas encore été actualisé.
                System.out.println("Prix en mémoire après UPDATE JPQL : " + article.getPrix());

// Recharger les valeurs depuis la base de données.
                session.refresh(article);

                System.out.println("Prix après refresh() : " + article.getPrix());

// Modifier la désignation après actualisation.
                article.setDesignation(article.getDesignation() + " - TEST");

                return null;
            });

            // Après le commit, on ouvre une nouvelle transaction.
            BigDecimal prixApresCommit = Jpa.factory().callInTransaction(session -> {
                Article article = session.find(Article.class, 1L);
                return article.getPrix();
            });

            System.out.println("Prix relu après commit : " + prixApresCommit);

        } finally {
            // Restauration des prix d'origine.
            Jpa.factory().callInTransaction(session -> {

                for (Map.Entry<Long, BigDecimal> entree : prixOrigine.entrySet()) {
                    session.createQuery(
                                    "update Article a set a.prix = :prix where a.id = :id"
                            )
                            .setParameter("prix", entree.getValue())
                            .setParameter("id", entree.getKey())
                            .executeUpdate();
                }

                // Restauration de la désignation d'origine.
                Article article = session.find(Article.class, 1L);
                article.setDesignation(designationOrigine);

                return null;
            });

            System.out.println("Prix et désignation d'origine restaurés.");
        }
    }

}
