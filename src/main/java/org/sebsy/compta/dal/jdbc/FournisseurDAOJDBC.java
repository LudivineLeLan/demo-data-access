package org.sebsy.compta.dal.jdbc;

import org.sebsy.compta.dal.FournisseurDAO;
import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAOJDBC implements FournisseurDAO {

    private static final String FIND_ALL_QUERY =
            "SELECT id, nom, rue, code_postal, ville FROM fournisseur";

    @Override
    public List<Fournisseur> findAll() throws SQLException {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        try (Connection cnx = Db.getDataSource().getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(FIND_ALL_QUERY)) {
            while (rs.next()) {
                Long id = rs.getLong("id");
                String nom = rs.getString("nom");
                Adresse adresse = new Adresse(
                        rs.getString("rue"),
                        rs.getString("code_postal"),
                        rs.getString("ville"));
                fournisseurs.add(new Fournisseur(id, nom, adresse));
            }
        } 
        return fournisseurs;
    }
}
