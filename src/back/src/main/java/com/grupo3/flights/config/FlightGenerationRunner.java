package com.grupo3.flights.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Creates the flights missed while the application was down. The daily creation is done by the
 * MySQL event declared in the migrations.
 */
@Component
public class FlightGenerationRunner implements ApplicationRunner {

    private final JdbcClient jdbc;

    public FlightGenerationRunner(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.sql("CALL generar_vuelos()").update();
    }
}
