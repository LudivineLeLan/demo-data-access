package org.sebsy.compta.dao.jpa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.dto.ArticleVue;
import org.sebsy.compta.dto.TotalBon;
import org.sebsy.compta.infra.Jpa;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ArticleDaoJpaTest {

    private ArticleDaoJpa dao;

    @BeforeEach
    void setUp() {
        dao = new ArticleDaoJpa();
        Jpa.statistiques().clear();
    }

    @Test
    void catalogueRetourneQuatreArticlesEtUneRequete() {
        // When
        List<ArticleVue> articles = dao.catalogue(0, 4);

        // Then
        assertThat(articles).hasSize(4);
        assertThat(articles)
                .extracting(ArticleVue::ref)
                .containsExactly("A01", "A02", "A03", "D01");

        assertThat(Jpa.statistiques().getPrepareStatementCount())
                .isEqualTo(1);
    }
    @Test
    void tableauDeBordRetourneSixBonsClassesParMontantEtUneRequete() {
        // When
        List<TotalBon> bons = dao.tableauDeBord();

        // Then
        assertThat(bons).hasSize(6);

        assertThat(bons)
                .extracting(TotalBon::montant)
                .containsExactly(
                        new BigDecimal("561.62"),
                        new BigDecimal("365.75"),
                        new BigDecimal("266.43"),
                        new BigDecimal("262.54"),
                        new BigDecimal("169.36"),
                        new BigDecimal("169.00")
                );

        assertThat(Jpa.statistiques().getPrepareStatementCount())
                .isEqualTo(1);
    }
}
