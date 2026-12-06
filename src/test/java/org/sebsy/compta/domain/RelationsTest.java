package org.sebsy.compta.domain;

import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.infra.Jpa;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RelationsTest {

    @Test
    void ajouteArticleAuFournisseurPuisLeRelit() {
        Article article = Jpa.factory().callInTransaction(session -> {
            Fournisseur fournisseur = session.find(Fournisseur.class, 3L);
            Article nouveau = new Article(
                    "TP081",
                    new BigDecimal("19.90"),
                    "Article de test TP 08",
                    true
            );
            fournisseur.ajouterArticle(nouveau);
            session.persist(nouveau);
            return nouveau;
        });

        try {
            Jpa.factory().runInTransaction(session -> {
                Article relu = session.find(Article.class, article.getId());
                assertThat(relu).isNotNull();
                assertThat(relu.getFournisseur().getId()).isEqualTo(3L);
            });
        } finally {
            Jpa.factory().runInTransaction(session -> {
                Article aSupprimer = session.find(Article.class, article.getId());
                if (aSupprimer != null) session.remove(aSupprimer);
            });
        }
    }

    @Test
    void fournisseur1ContientQuatreArticles() {
        Jpa.factory().runInTransaction(session -> {
            Fournisseur fournisseur = session.find(Fournisseur.class, 1L);
            assertThat(fournisseur.getArticles()).hasSize(4);
        });
    }

    @Test
    void fournisseurLazyEstRefuseHorsTransaction() {
        Article article = Jpa.factory().callInTransaction(session ->
                session.find(Article.class, 1L)
        );

        assertThatThrownBy(() -> article.getFournisseur().getNom())
                .isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void miroirSeulementRefuseLArticleSansFournisseur() {
        var stats = Jpa.factory().getStatistics();
        stats.clear();

        assertThatThrownBy(() -> Jpa.factory().runInTransaction(session -> {
            Fournisseur fournisseur = session.find(Fournisseur.class, 3L);

            Article article = new Article(
                    "TP08M",
                    new BigDecimal("21.50"),
                    "Article ajouté seulement au miroir",
                    true
            );

            try {
                Field collection = Fournisseur.class.getDeclaredField("articles");
                collection.setAccessible(true);
                @SuppressWarnings("unchecked")
                java.util.List<Article> articles =
                        (java.util.List<Article>) collection.get(fournisseur);
                articles.add(article);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }

            session.persist(article);
        })).isInstanceOf(RuntimeException.class);

        assertThat(stats.getEntityLoadCount()).isGreaterThanOrEqualTo(1);
    }
}
