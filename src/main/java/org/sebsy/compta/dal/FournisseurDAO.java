package org.sebsy.compta.dal;

import org.sebsy.compta.domain.Fournisseur;

import java.sql.SQLException;
import java.util.List;

public interface FournisseurDAO {
    List<Fournisseur> findAll() throws SQLException;
}
