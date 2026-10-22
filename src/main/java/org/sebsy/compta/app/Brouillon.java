package org.sebsy.compta.app;

import org.sebsy.compta.dao.jdbc.BonDaoJdbc;


import java.sql.SQLException;

public class Brouillon {
    public static void main(String[] args) throws SQLException {
        BonDaoJdbc dao = new BonDaoJdbc();
        System.out.println("Délai : " + dao.delai(7));
    }
}