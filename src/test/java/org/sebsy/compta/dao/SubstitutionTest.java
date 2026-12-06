package org.sebsy.compta.dao;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.sebsy.compta.dao.jdbc.FournisseurDaoJdbc;
import org.sebsy.compta.dao.jpa.FournisseurDaoJpa;
import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Fournisseur;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubstitutionTest {

    static Stream<FournisseurDao> implementations() {
        return Stream.of(new FournisseurDaoJdbc(), new FournisseurDaoJpa());
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void respecteLeContratEtLesEchecs(FournisseurDao dao) {
        assertThat(dao.toutes()).isNotEmpty();
        assertThat(dao.parId(1).map(Fournisseur::getNom)).contains("Française d'Imports");
        assertThat(dao.parId(999)).isEmpty();
        assertThat(dao.parNom("Française d'Imports")).isPresent();
        assertThat(dao.parVille("Nantes")).isNotEmpty();

        Fournisseur test = dao.creer(new Fournisseur("TP07 Test Unique", Adresse.ville("Nantes")));
        try {
            assertThat(dao.renommer(test.getId(), "TP07 Test Renommé")).isTrue();
            assertThat(dao.parId(test.getId()).orElseThrow().getNom()).isEqualTo("TP07 Test Renommé");

            assertThatThrownBy(() -> dao.supprimer(1)).isInstanceOf(PersistenceFailure.class);
            assertThatThrownBy(() -> dao.creer(new Fournisseur("Française d'Imports", Adresse.ville("Nantes"))))
                    .isInstanceOf(PersistenceFailure.class);
        } finally {
            dao.supprimer(test.getId());
        }
    }
}
