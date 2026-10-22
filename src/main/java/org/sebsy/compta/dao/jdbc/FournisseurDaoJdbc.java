package org.sebsy.compta.dao.jdbc;

import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FournisseurDaoJdbc {

    private static final String SELECT_COLUMNS =
            "SELECT id, nom, rue, code_postal, ville FROM fournisseur";

    public List<Fournisseur> findAll() throws SQLException {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement statement = cnx.prepareStatement(SELECT_COLUMNS);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                fournisseurs.add(versFournisseur(rs));
            }
        }
        return fournisseurs;
    }

    public Optional<Fournisseur> findById(long id) throws SQLException {
        Fournisseur fournisseur = null;
        String sql = SELECT_COLUMNS + " WHERE id = ?";
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement statement = cnx.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    fournisseur = versFournisseur(rs);
                }
            }
        }
        return Optional.ofNullable(fournisseur);
    }

    public Optional<Fournisseur> byName(String nom) throws SQLException {
        Fournisseur fournisseur = null;
        String sql = SELECT_COLUMNS + " WHERE nom = ?";
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement statement = cnx.prepareStatement(sql)) {
            statement.setString(1, nom);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    fournisseur = versFournisseur(rs);
                }
            }
        }
        return Optional.ofNullable(fournisseur);
    }

    public List<Fournisseur> byVille(String ville) throws SQLException {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        String sql = SELECT_COLUMNS + " WHERE ville = ?";
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement statement = cnx.prepareStatement(sql)) {
            statement.setString(1, ville);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    fournisseurs.add(versFournisseur(rs));
                }
            }
        }
        return fournisseurs;
    }

    public List<Fournisseur> byCodePostal(String codePostal) throws SQLException {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        String sql = SELECT_COLUMNS + " WHERE code_postal = ?";
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement statement = cnx.prepareStatement(sql)) {
            statement.setString(1, codePostal);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    fournisseurs.add(versFournisseur(rs));
                }
            }
        }
        return fournisseurs;
    }

    private static Fournisseur versFournisseur(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nom = rs.getString("nom");
        Adresse adresse = new Adresse(
                rs.getString("rue"),
                rs.getString("code_postal"),
                rs.getString("ville"));
        return new Fournisseur(id, nom, adresse);
    }

    public Fournisseur creer(Fournisseur f) throws SQLException {
        String sql = """
            
                INSERT INTO fournisseur (nom, rue, code_postal, ville)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement ps =
                     cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getNom());
            ps.setString(2, f.getAdresse().rue());
            ps.setString(3, f.getAdresse().codePostal());
            ps.setString(4, f.getAdresse().ville());

            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (!cles.next()) {
                    throw new SQLException("La base n'a pas renvoyé l'identifiant généré.");
                }
                return new Fournisseur(cles.getLong(1), f.getNom(), f.getAdresse());
            }
        }
    }

    public boolean renommer(long id, String nom) throws SQLException {
        String sql = "UPDATE fournisseur SET nom = ? WHERE id = ?";
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(long id) throws SQLException {
        String sql = "DELETE FROM fournisseur WHERE id = ?";
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }
    }

