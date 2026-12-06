package org.sebsy.compta.dao.jdbc;

import org.sebsy.compta.dao.FournisseurDao;
import org.sebsy.compta.dao.PersistenceFailure;
import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FournisseurDaoJdbc implements FournisseurDao {

    private static final String SELECT_COLUMNS =
            "SELECT id, nom, rue, code_postal, ville FROM fournisseur";

    @Override
    public List<Fournisseur> toutes() {
        try {
            return findAll();
        } catch (SQLException e) {
            throw new PersistenceFailure("Lecture JDBC impossible", e);
        }
    }

    public List<Fournisseur> findAll() throws SQLException {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement statement = cnx.prepareStatement(SELECT_COLUMNS);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) fournisseurs.add(versFournisseur(rs));
        }
        return fournisseurs;
    }

    @Override
    public Optional<Fournisseur> parId(long id) {
        try {
            return findById(id);
        } catch (SQLException e) {
            throw new PersistenceFailure("Lecture JDBC impossible", e);
        }
    }

    public Optional<Fournisseur> findById(long id) throws SQLException {
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement statement = cnx.prepareStatement(SELECT_COLUMNS + " WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(versFournisseur(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<Fournisseur> parNom(String nom) {
        try {
            return byName(nom);
        } catch (SQLException e) {
            throw new PersistenceFailure("Lecture JDBC impossible", e);
        }
    }

    public Optional<Fournisseur> byName(String nom) throws SQLException {
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement statement = cnx.prepareStatement(SELECT_COLUMNS + " WHERE nom = ?")) {
            statement.setString(1, nom);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(versFournisseur(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Fournisseur> parVille(String ville) {
        try {
            return byVille(ville);
        } catch (SQLException e) {
            throw new PersistenceFailure("Lecture JDBC impossible", e);
        }
    }

    public List<Fournisseur> byVille(String ville) throws SQLException {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement statement = cnx.prepareStatement(SELECT_COLUMNS + " WHERE ville = ?")) {
            statement.setString(1, ville);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) fournisseurs.add(versFournisseur(rs));
            }
        }
        return fournisseurs;
    }

    @Override
    public Fournisseur creer(Fournisseur f) {
        String sql = "INSERT INTO fournisseur (nom, rue, code_postal, ville) VALUES (?, ?, ?, ?)";
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getNom());
            ps.setString(2, f.getAdresse().rue());
            ps.setString(3, f.getAdresse().codePostal());
            ps.setString(4, f.getAdresse().ville());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (!cles.next()) throw new SQLException("La base n'a pas renvoyé l'identifiant généré.");
                return new Fournisseur(cles.getLong(1), f.getNom(), f.getAdresse());
            }
        } catch (SQLException e) {
            throw new PersistenceFailure("Création JDBC impossible", e);
        }
    }

    @Override
    public boolean renommer(long id, String nom) {
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement ps = cnx.prepareStatement("UPDATE fournisseur SET nom = ? WHERE id = ?")) {
            ps.setString(1, nom);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenceFailure("Renommage JDBC impossible", e);
        }
    }

    @Override
    public boolean supprimer(long id) {
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM fournisseur WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenceFailure("Suppression JDBC impossible", e);
        }
    }

    private static Fournisseur versFournisseur(ResultSet rs) throws SQLException {
        return new Fournisseur(
                rs.getLong("id"),
                rs.getString("nom"),
                new Adresse(rs.getString("rue"), rs.getString("code_postal"), rs.getString("ville"))
        );
    }
}