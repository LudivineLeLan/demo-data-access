package org.sebsy.compta.app;

import org.sebsy.compta.dao.jdbc.BonDaoJdbc;
import org.sebsy.compta.dao.jdbc.FournisseurDaoJdbc;
import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Fournisseur;

import java.sql.SQLException;

public class EssaiFournisseurs {
    public static void main(String[] args) throws SQLException {
        FournisseurDaoJdbc fournisseurs = new FournisseurDaoJdbc();
        BonDaoJdbc bons = new BonDaoJdbc();

        System.out.println("findAll().size() : " + fournisseurs.findAll().size());
        System.out.println("findById(2) : " + fournisseurs.findById(2));
        System.out.println("findById(999) : " + fournisseurs.findById(999));
        System.out.println("findByVille(Nantes) : " + fournisseurs.byVille("Nantes"));

        Fournisseur cree = fournisseurs.creer(
                new Fournisseur("Peinture Express", Adresse.ville("Nantes")));
        System.out.println("creer : " + cree);

        try {
            System.out.println("renommer : "
                    + fournisseurs.renommer(cree.getId(), "Peinture Express renommée"));
            System.out.println("renommer(999, X) : "
                    + fournisseurs.renommer(999, "X"));
        } finally {
            System.out.println("supprimer : " + fournisseurs.supprimer(cree.getId()));
        }

        System.out.println("delai(1) : " + bons.delai(1));
        System.out.println("delai(7) : " + bons.delai(7));
    }
}