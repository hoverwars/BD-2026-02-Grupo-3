package com.grupo3.flights.db;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

@SpringBootTest
@Import(MySqlTestContainerConfig.class)
class MigrationTest {

    @Autowired
    private JdbcClient jdbc;

    @Test
    void v1MigrationCreatesSchema() {
        int tables = jdbc.sql("""
                SELECT COUNT(*) FROM information_schema.tables
                WHERE table_schema = DATABASE() AND table_name IN ('Aeropuerto', 'Vuelo', 'Boleto')
                """)
                .query(Integer.class)
                .single();
        assertThat(tables).isEqualTo(3);
    }
}
