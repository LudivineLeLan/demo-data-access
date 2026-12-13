package org.sebsy.compta.domain;

import org.junit.jupiter.api.Test;
import org.sebsy.compta.infra.Jpa;
import org.sebsy.compta.service.Conflit;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CompositionTest {

    @Test
    void creationComplete() {
        var stats = Jpa.factory().getStatistics();
        stats.clear();

        Bon bonCree = Jpa.factory().callInTransaction(session -> {
            Fournisseur fournisseur2 = session.getReference(Fournisseur.class, 2L);
            Article article2 = session.getReference(Article.class, 2L);
            Article article3 = session.getReference(Article.class, 3L);
            Article article9 = session.getReference(Article.class, 9L);

            Bon bon = new Bon(99012, LocalDateTime.now(), fournisseur2);
            bon.ajouterLigne(article2, 2);
            bon.ajouterLigne(article3, 1);
            bon.ajouterLigne(article9, 4);

            session.persist(bon);
            return bon;
        });

        long prepareStatementCount = stats.getPrepareStatementCount();

        try {
            assertThat(stats.getEntityInsertCount()).isEqualTo(4L);

            Jpa.factory().runInTransaction(session -> {
                Long nbLignes = session.createQuery(
                                "select count(l) from Ligne l where l.bon.id = :bonId",
                                Long.class
                        )
                        .setParameter("bonId", bonCree.getId())
                        .getSingleResult();

                assertThat(nbLignes).isEqualTo(3L);
            });

            System.out.println("getPrepareStatementCount() = " + prepareStatementCount);
        } finally {
            if (bonCree != null && bonCree.getId() != null) {
                Jpa.factory().runInTransaction(session -> {
                    Bon aSupprimer = session.find(Bon.class, bonCree.getId());
                    if (aSupprimer != null) {
                        session.remove(aSupprimer);
                    }
                });
            }
        }
    }

    @Test
    void suppressionLigne() {
        Bon bonCree = Jpa.factory().callInTransaction(session -> {
            Fournisseur fournisseur2 = session.getReference(Fournisseur.class, 2L);
            Article article2 = session.getReference(Article.class, 2L);
            Article article3 = session.getReference(Article.class, 3L);
            Article article9 = session.getReference(Article.class, 9L);

            Bon bon = new Bon(99015, LocalDateTime.now(), fournisseur2);
            bon.ajouterLigne(article2, 2);
            bon.ajouterLigne(article3, 1);
            bon.ajouterLigne(article9, 4);

            session.persist(bon);
            return bon;
        });

        try {
            // 1. Recharger le bon, retirer une ligne et valider la transaction
            Jpa.factory().runInTransaction(session -> {
                Bon bonRecharge = session.find(Bon.class, bonCree.getId());
                assertThat(bonRecharge).isNotNull();
                assertThat(bonRecharge.getLignes()).hasSize(3);

                Ligne ligneARetirer = bonRecharge.getLignes().getFirst();
                bonRecharge.retirerLigne(ligneARetirer);
            });

            // 2. Vérifier que la ligne a disparu de compo
            Jpa.factory().runInTransaction(session -> {
                Long nbLignesRestantes = session.createQuery(
                                "select count(l) from Ligne l where l.bon.id = :bonId",
                                Long.class
                        )
                        .setParameter("bonId", bonCree.getId())
                        .getSingleResult();

                assertThat(nbLignesRestantes).isEqualTo(2L);
            });
        } finally {
            if (bonCree != null && bonCree.getId() != null) {
                Jpa.factory().runInTransaction(session -> {
                    Bon aSupprimer = session.find(Bon.class, bonCree.getId());
                    if (aSupprimer != null) {
                        session.remove(aSupprimer);
                    }
                });
            }
        }
    }

    @Test
    void doublonArticle() {
        var stats = Jpa.factory().getStatistics();
        stats.clear();

        assertThatThrownBy(() -> Jpa.factory().runInTransaction(session -> {
            Fournisseur fournisseur2 = session.getReference(Fournisseur.class, 2L);
            Article article2 = session.getReference(Article.class, 2L);

            Bon bon = new Bon(99014, LocalDateTime.now(), fournisseur2);
            bon.ajouterLigne(article2, 1);
            bon.ajouterLigne(article2, 2);

            session.persist(bon);
        }))
                .isInstanceOf(Conflit.class)
                .hasMessageContaining("Article déjà présent");

        // La protection métier en mémoire bloque avant toute insertion en base
        assertThat(stats.getEntityInsertCount()).isEqualTo(0L);
    }

    @Test
    void livrerRefuseBrouillon() {
        Bon bonCree = Jpa.factory().callInTransaction(session -> {
            Fournisseur fournisseur2 = session.getReference(Fournisseur.class, 2L);
            Article article2 = session.getReference(Article.class, 2L);

            Bon bon = new Bon(99013, LocalDateTime.now(), fournisseur2);
            bon.ajouterLigne(article2, 1);
            session.persist(bon);
            return bon;
        });

        try {
            // 1. Sur un bon BROUILLON : livraison refusée
            Jpa.factory().runInTransaction(session -> {
                Bon bon = session.find(Bon.class, bonCree.getId());
                assertThatThrownBy(() -> bon.livrer(3))
                        .isInstanceOf(IllegalStateException.class);
                assertThat(bon.getStatut()).isEqualTo(Statut.BROUILLON);
            });

            // 2. Après valider() : livraison acceptée
            Jpa.factory().runInTransaction(session -> {
                Bon bon = session.find(Bon.class, bonCree.getId());
                bon.valider();
                bon.livrer(3);
            });

            // 3. Relecture en base : statut LIVRE et délai enregistré
            Jpa.factory().runInTransaction(session -> {
                Bon relu = session.find(Bon.class, bonCree.getId());
                assertThat(relu.getStatut()).isEqualTo(Statut.LIVRE);
                assertThat(relu.getDelai()).isEqualTo(3);
            });
        } finally {
            if (bonCree != null && bonCree.getId() != null) {
                Jpa.factory().runInTransaction(session -> {
                    Bon aSupprimer = session.find(Bon.class, bonCree.getId());
                    if (aSupprimer != null) {
                        session.remove(aSupprimer);
                    }
                });
            }
        }
    }
}