package org.sebsy.compta.app;

import org.sebsy.compta.infra.Env;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PremierContact {
    public static void main(String[] args) throws SQLException {
        String url = Env.required("DB_URL");
        String user = Env.required("DB_USER");
        String password = Env.required("DB_PASSWORD");

        try (Connection cnx = DriverManager.getConnection(url, user, password);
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
    }
}