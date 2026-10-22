package org.sebsy.compta.app;

import org.sebsy.compta.infra.Db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PremierContact {
    public static void main(String[] args) throws SQLException {

        try (Connection cnx = Db.getdataSource().getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM fournisseur")) {

            System.out.println("Classe de la connexion : " + cnx.getClass().getName());

            rs.next();
            System.out.println("Nombre de fournisseurs : " + rs.getInt(1));

            // Liste des fournisseurs : nouvelle requête, donc nouveau Statement
            try (Statement st2 = cnx.createStatement();
                 ResultSet rs2 = st2.executeQuery("SELECT id, nom, ville FROM fournisseur")) {
                while (rs2.next()) {
                    System.out.println(rs2.getInt("id") + " | "
                            + rs2.getString("nom") + " | "
                            + rs2.getString("ville"));
                }
            }
        }

        Db.close();
    }
}