package org.sebsy.compta.bons;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

/** Jalon 3 : chaque refus du contrat, en ProblemDetail. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class Jalon3Test {

    @Autowired
    MockMvcTester mvc;

    private MockMvcTester.MockMvcRequestBuilder poster(String json) {
        return mvc.post().uri("/api/bons").contentType(MediaType.APPLICATION_JSON).content(json);
    }

    @Test
    void uneQuantiteNulleRend400AvecLeChamp() {
        assertThat(poster("""
                {"fournisseurId":3,"lignes":[{"articleId":6,"quantite":0}]}"""))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().hasPath("$.champs['lignes[0].quantite']");
    }

    @Test
    void unBonSansLigneRend400() {
        assertThat(poster("""
                {"fournisseurId":3,"lignes":[]}"""))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().hasPath("$.champs.lignes");
    }

    @Test
    void unFournisseurInconnuRend404() {
        assertThat(poster("""
                {"fournisseurId":99,"lignes":[{"articleId":6,"quantite":1}]}"""))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void unArticleInconnuRend404() {
        assertThat(poster("""
                {"fournisseurId":3,"lignes":[{"articleId":999,"quantite":1}]}"""))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void lArticleDUnAutreFournisseurRend409() {
        assertThat(poster("""
                {"fournisseurId":3,"lignes":[{"articleId":1,"quantite":1}]}"""))
                .hasStatus(HttpStatus.CONFLICT)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.detail").asString().contains("A01");
    }

    @Test
    void deuxLignesDuMemeArticleRendent409() {
        assertThat(poster("""
                {"fournisseurId":3,"lignes":[{"articleId":6,"quantite":1},{"articleId":6,"quantite":2}]}"""))
                .hasStatus(HttpStatus.CONFLICT)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.detail").asString().contains("D03");
    }

    @Test
    void unBonInconnuRend404EnProblemDetail() {
        assertThat(mvc.get().uri("/api/bons/999"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }
}
