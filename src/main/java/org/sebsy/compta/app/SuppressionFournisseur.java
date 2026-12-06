package org.sebsy.compta.app;

import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;

import java.math.BigDecimal;

public class SuppressionFournisseur {
    public static void main(String[] args) {
        try {
            tentativerSuppression(1L, "fournisseur 1 avec articles");

            Fournisseur test = Jpa.factory().callInTransaction(session -> {
                Fournisseur fournisseur = new Fournisseur(
                        "TP08 Suppression Test",
                        Adresse.ville("Nantes")
                );
                Article article1 = new Article(
                        "SP01",
                        new BigDecimal("10.00"),
                        "Premier article test suppression",
                        true
                );
                Article article2 = new Article(
                        "SP02",
                        new BigDecimal("20.00"),
                        "Deuxième article test suppression",
                        true
                );
                fournisseur.ajouterArticle(article1);
                fournisseur.ajouterArticle(article2);
                session.persist(fournisseur);
                session.persist(article1);
                session.persist(article2);
                return fournisseur;
            });

            try {
                tentativerSuppression(test.getId(), "fournisseur test avec deux articles");
            } finally {
                Jpa.factory().runInTransaction(session -> {
                    Fournisseur fournisseur = session.find(Fournisseur.class, test.getId());
                    if (fournisseur == null) return;
                    for (Article article : fournisseur.getArticles()) {
                        session.remove(article);
                    }
                    session.remove(fournisseur);
                });
            }
        } finally {
            Jpa.close();
        }
    }

    private static void tentativerSuppression(Long id, String libelle) {
        try {
            Jpa.factory().runInTransaction(session -> {
                Fournisseur fournisseur = session.find(Fournisseur.class, id);
                if (fournisseur == null) {
                    System.out.println(libelle + " : fournisseur absent");
                    return;
                }
                fournisseur.getArticles();
                session.remove(fournisseur);
            });
            System.out.println(libelle + " : supprimé");
        } catch (RuntimeException e) {
            System.out.println(libelle + " : refusé - "
                    + e.getClass().getSimpleName()
                    + " - " + e.getMessage());
        }
    }
}
