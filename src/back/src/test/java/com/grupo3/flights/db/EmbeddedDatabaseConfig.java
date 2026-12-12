package com.grupo3.flights.db;

import javax.sql.DataSource;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import ch.vorburger.exec.ManagedProcessException;
import ch.vorburger.mariadb4j.DB;
import ch.vorburger.mariadb4j.DBConfigurationBuilder;

/**
 * Starts an embedded MariaDB (MySQL-compatible, no Docker) on a free port and exposes it as the
 * application DataSource. Flyway then applies the real migrations on it.
 */
@TestConfiguration(proxyBeanMethods = false)
public class EmbeddedDatabaseConfig {

    private static final String DATABASE = "aviacion";

    @Bean(destroyMethod = "stop")
    DB embeddedDatabase() throws ManagedProcessException {
        DBConfigurationBuilder config = DBConfigurationBuilder.newBuilder();
        config.setPort(0); // pick a free port
        config.setSecurityDisabled(false); // CREATE EVENT is refused without grant tables
        DB db = DB.newEmbeddedDB(config.build());
        db.start();
        return db;
    }

    @Bean
    DataSource dataSource(DB db) {
        return DataSourceBuilder.create()
                .url("jdbc:mysql://localhost:" + db.getConfiguration().getPort() + "/" + DATABASE + "?createDatabaseIfNotExist=true")
                .username("root")
                .password("")
                .build();
    }
}
