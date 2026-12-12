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

/** Jalon 2 : créer un bon. Rolled back after each test. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class Jalon2Test {

    static final String BON = """
            {"fournisseurId":3,"lignes":[{"articleId":6,"quantite":20},{"articleId":8,"quantite":2}]}""";

    @Autowired
    MockMvcTester mvc;

    @Test
    void creerRend201LocationEtLeBon() {
        assertThat(mvc.post().uri("/api/bons").contentType(MediaType.APPLICATION_JSON).content(BON))
                .hasStatus(HttpStatus.CREATED)
                .satisfies(r -> assertThat(r.getResponse().getHeader("Location")).matches("/api/bons/\\d+"))
                .bodyJson().isLenientlyEqualTo("""
                        {"fournisseur":"Dubois & Fils","statut":"BROUILLON","totalHt":60.50,
                         "lignes":[{"ref":"D03","quantite":20,"montant":36.00},
                                   {"ref":"D04","quantite":2,"montant":24.50}]}""");
    }

    @Test
    void leNumeroEstAttribueParLApi() {
        var cree = mvc.post().uri("/api/bons").contentType(MediaType.APPLICATION_JSON).content(BON).exchange();
        String location = cree.getResponse().getHeader("Location");
        assertThat(location).isNotNull();
        int numero = Integer.parseInt(location.substring(location.lastIndexOf('/') + 1));
        // The number in Location is the one in the body, and it was not sent by the client.
        assertThat(cree).bodyJson().extractingPath("$.numero").isEqualTo(numero);
        assertThat(mvc.get().uri(location)).hasStatus(HttpStatus.OK)
                .bodyJson().extractingPath("$.totalHt").isEqualTo(60.50);
    }
}
