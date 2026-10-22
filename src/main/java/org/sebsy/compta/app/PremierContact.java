package org.sebsy.compta.app;

import org.sebsy.compta.dal.FournisseurDAO;
import org.sebsy.compta.dal.jdbc.FournisseurDAOJDBC;
import org.sebsy.compta.domain.Fournisseur;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class PremierContact {
    private static final Logger LOGGER = LoggerFactory.getLogger(PremierContact.class);

    public static void main(String[] args) {
        FournisseurDAO dao = new FournisseurDAOJDBC();
        try {
            List<Fournisseur> listeDesFournisseurs = dao.findAll();
            listeDesFournisseurs.forEach(System.out::println);
        } catch (java.sql.SQLException e) {
            LOGGER.error("Impossible de récupérer les fournisseurs.", e);
        }
    }
}