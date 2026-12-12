package org.sebsy.compta.bons;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

/** Jalon 1 : lire un bon. Bon 3 of the starting data: Dubois & Fils, three lines. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class Jalon1Test {

    @Autowired
    MockMvcTester mvc;

    @Test
    void leBon3EtSonTotal() {
        assertThat(mvc.get().uri("/api/bons/3"))
                .hasStatus(HttpStatus.OK)
                .bodyJson().isLenientlyEqualTo("""
                        {"numero":3,"fournisseur":"Dubois & Fils","statut":"LIVRE","totalHt":365.75,
                         "lignes":[{"ref":"D01","quantite":25,"montant":110.00},
                                   {"ref":"D03","quantite":40,"montant":72.00},
                                   {"ref":"D04","quantite":15,"montant":183.75}]}""");
    }

    @Test
    void unNumeroInconnu() {
        assertThat(mvc.get().uri("/api/bons/999")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void aucuneEntiteNeSort() {
        assertThat(mvc.get().uri("/api/bons/3")).hasStatus(HttpStatus.OK).bodyJson()
                .doesNotHavePath("$.fournisseur.nom")
                .doesNotHavePath("$.lignes[0].bon");
    }
}
