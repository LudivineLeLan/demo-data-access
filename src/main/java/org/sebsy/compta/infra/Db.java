package org.sebsy.compta.infra;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public final class Db {

    private static final HikariDataSource DATA_SOURCE;

    //bloc d'initialisation static, s'éxécute au moment du chargement
    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(Env.required("DB_URL"));
        config.setUsername(Env.required("DB_USER"));
        config.setPassword(Env.required("DB_PASSWORD"));
        config.setPoolName("compta-pool");
        config.setMaximumPoolSize(5);
        config.setConnectionTimeout(3_000);
        config.setLeakDetectionThreshold(20_000);

        DATA_SOURCE = new HikariDataSource(config);// une fois au démarrage
    }

    private Db() {
    }


    public static DataSource dataSource() {
        return DATA_SOURCE;
    }

    public static DataSource getDataSource() {
        return dataSource();
    }

    public static void close(){
        DATA_SOURCE.close();
    }
}