package org.sebsy.compta.web;

import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.service.ArticleDto;
import org.sebsy.compta.service.CatalogueService;
import org.sebsy.compta.service.NouvelArticle;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ArticleControllerTest {

    private CatalogueService catalogue;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        catalogue = mock(CatalogueService.class);
        var validator = new SpringValidatorAdapter(
                Validation.buildDefaultValidatorFactory().getValidator()
        );
        mvc = MockMvcBuilders.standaloneSetup(new ArticleController(catalogue))
                .setValidator(validator)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void litUnArticle() throws Exception {
        when(catalogue.trouver(1L)).thenReturn(
                new ArticleDto(1L, "A01", "Perceuse P1", new BigDecimal("74.99"))
        );

        mvc.perform(get("/api/articles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void retourneLesArticlesDunFournisseur() throws Exception {
        when(catalogue.parFournisseur(3L)).thenReturn(List.of(
                new ArticleDto(6L, "D03", "Boulon acier", new BigDecimal("1.80"))
        ));

        mvc.perform(get("/api/fournisseurs/3/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ref").value("D03"));
    }

    @Test
    void retourneUnePage() throws Exception {
        var page = new PageImpl<>(List.of(
                new ArticleDto(7L, "A03", "Perceuse ├á colonne", new BigDecimal("185.25"))
        ), PageRequest.of(0, 3), 12);
        when(catalogue.page(any())).thenReturn(page);

        mvc.perform(get("/api/articles?page=0&size=3&sort=prix,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].ref").value("A03"));
    }

    @Test
    void creeUnArticleAvecLocation() throws Exception {
        when(catalogue.creer(any(NouvelArticle.class))).thenReturn(
                new ArticleDto(13L, "D07", "Niveau ├á bulle 60 cm", new BigDecimal("18.90"))
        );

        mvc.perform(post("/api/articles")
                        .contentType("application/json")
                        .content("{\"ref\":\"D07\",\"designation\":\"Niveau ├á bulle 60 cm\",\"prix\":18.90,\"fournisseurId\":3}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/articles/13"));
    }

    @Test
    void refuseUnPostInvalide() throws Exception {
        mvc.perform(post("/api/articles")
                        .contentType("application/json")
                        .content("{\"ref\":\"\",\"designation\":\"\",\"prix\":-1,\"fournisseurId\":null}"))
                .andExpect(status().isBadRequest());
    }
}
