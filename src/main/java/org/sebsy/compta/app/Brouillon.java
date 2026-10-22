package org.sebsy.compta.app;

import org.sebsy.compta.dao.jdbc.FournisseurDaoJdbc;
import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Fournisseur;

import java.sql.SQLException;

public class Brouillon {
    public static void main(String[] args) throws SQLException {
        FournisseurDaoJdbc dao = new FournisseurDaoJdbc();
        Fournisseur test = new Fournisseur(
                "Fournisseur brouillon",
                new Adresse("1 rue du Test", "75001", "Paris"));

        Fournisseur cree = dao.creer(test);
        System.out.println(cree);
    }
}