package org.sebsy.compta.app;

import org.sebsy.compta.infra.Env;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MesurePool {

    private static final int NB = 100;

    public static void main(String[] args) throws SQLException {
        String url = Env.required("DB_URL");
        String user = Env.required("DB_USER");
        String password = Env.required("DB_PASSWORD");

        // Démarre le pool AVANT le chronomètre
        try (Connection cnx = org.sebsy.compta.infra.Db.getDataSource().getConnection()) {
        }

        long debut = System.nanoTime();
        for (int i = 0; i < NB; i++) {
            try (Connection cnx = DriverManager.getConnection(url, user, password)) {
                // ouverture + fermeture
            }
        }
        long dureeDriverManager = System.nanoTime() - debut;

        debut = System.nanoTime();
        for (int i = 0; i < NB; i++) {
            try (Connection cnx = org.sebsy.compta.infra.Db.getDataSource().getConnection()) {
                // emprunt + restitution
            }
        }
        long dureePool = System.nanoTime() - debut;

        System.out.println("DriverManager : " + dureeDriverManager / NB / 1000.0 + " µs par connexion");
        System.out.println("Pool          : " + dureePool / NB / 1000.0 + " µs par connexion");

        org.sebsy.compta.infra.Db.close();
    }
}