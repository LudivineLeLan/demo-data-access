package org.sebsy.compta.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class CatalogueServiceTest {

    @Autowired
    CatalogueService catalogue;

    @Test
    void articlesDuFournisseur3TriesParPrix() {
        var articles = catalogue.parFournisseur(3L);

        assertThat(articles)
                .extracting(ArticleDto::ref)
                .containsExactly("D03", "D01", "D04");
    }

    @Test
    void fournisseurInconnu() {
        assertThatThrownBy(() -> catalogue.parFournisseur(99L))
                .isInstanceOf(Introuvable.class)
                .hasMessage("Fournisseur 99 introuvable");
    }

    @Test
    void toutLeCatalogueTrieParReference() {
        var articles = catalogue.tous();

        assertThat(articles)
                .extracting(ArticleDto::ref)
                .containsExactly("A01", "A02", "A03", "A04", "D01", "D03", "D04", "F01", "F02", "F03", "F04", "F05");
    }
}
