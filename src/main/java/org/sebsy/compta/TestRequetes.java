package org.sebsy.compta;

import org.hibernate.Session;
import org.sebsy.compta.domain.Bon;
import org.sebsy.compta.infra.Jpa;

import java.util.List;

public class TestRequetes {

    public static void main(String[] args) {
        try (Session session = Jpa.factory().openSession()) {

            // Première requête : récupération des bons
            List<Bon> bons = session.createQuery(
                    "select b from Bon b join b.lignes l where l.quantite > 10",
                    Bon.class
            ).getResultList();

            System.out.println("Résultats de la première requête : " + bons.size());

            // Deuxième requête : récupération des numéros de bons
            List<Integer> numeros = session.createQuery(
                    "select b.numero from Bon b join b.lignes l where l.quantite > 10",
                    Integer.class
            ).getResultList();

            System.out.println("Résultats de la deuxième requête : " + numeros.size());

            System.out.println("Bons : " + bons);
            System.out.println("Numéros : " + numeros);
        } finally {
            Jpa.close();
        }
    }
}