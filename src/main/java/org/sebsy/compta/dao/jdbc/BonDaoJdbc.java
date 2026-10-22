package org.sebsy.compta.dao.jdbc;


import org.sebsy.compta.infra.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class BonDaoJdbc {
    public Optional<Integer> delai (long idBon) throws SQLException {
        String sql = "SELECT delai FROM bon WHERE id = ?";
        try (Connection cnx = Db.dataSource().getConnection();
             PreparedStatement statement = cnx.prepareStatement(sql)) {
            statement.setLong(1, idBon);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    Integer delaiObjet = rs.getObject("delai", Integer.class);

                    return Optional.ofNullable(delaiObjet);
                }
                return Optional.empty();
            }
        }
    }
}