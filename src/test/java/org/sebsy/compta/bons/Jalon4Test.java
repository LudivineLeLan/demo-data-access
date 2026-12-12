package org.sebsy.compta.bons;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

/**
 * Jalon 4 : les bons d'un fournisseur, paginés. Dubois & Fils has two orders in the starting data and
 * gains one per order created by hand: counts are bounds, the first order by number is fixed.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class Jalon4Test {

    @Autowired
    MockMvcTester mvc;

    @Test
    void unePageDeBons() throws Exception {
        var reponse = mvc.get().uri("/api/fournisseurs/3/bons?page=0&size=1&sort=numero").exchange();
        assertThat(reponse).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.content[0].numero", n -> n.assertThat().isEqualTo(3))
                .hasPathSatisfying("$.page.size", n -> n.assertThat().isEqualTo(1));

        String json = reponse.getResponse().getContentAsString();
        int total = JsonPath.read(json, "$.page.totalElements");
        int pages = JsonPath.read(json, "$.page.totalPages");
        assertThat(total).isGreaterThanOrEqualTo(2);
        // One order per page: as many pages as orders.
        assertThat(pages).isEqualTo(total);
    }

    @Test
    void unTriInconnuRend400() {
        assertThat(mvc.get().uri("/api/fournisseurs/3/bons?sort=inconnu")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void unFournisseurInconnu() {
        assertThat(mvc.get().uri("/api/fournisseurs/99/bons")).hasStatus(HttpStatus.NOT_FOUND);
    }
}
