package com.grupo3.flights.persistence;

import java.util.Objects;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.grupo3.flights.model.PersonEntity;

@Repository
public class JdbcPersonRepository implements IPersonRepository {

    private final JdbcClient jdbc;

    public JdbcPersonRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<PersonEntity> findByDocumentNumber(String documentNumber) {
        return jdbc.sql("""
                SELECT idPersona, documento, nombres, apellidos, client
                FROM Persona
                WHERE documento = :documentNumber
                """)
                .param("documentNumber", documentNumber)
                .query((rs, rowNum) -> new PersonEntity(
                        rs.getInt("idPersona"),
                        rs.getString("documento"),
                        rs.getString("nombres"),
                        rs.getString("apellidos"),
                        rs.getObject("client", Integer.class)))
                .optional();
    }

    @Override
    public int insert(PersonEntity person) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO Persona (documento, nombres, apellidos, client)
                VALUES (:documentNumber, :firstNames, :lastNames, :clientId)
                """)
                .param("documentNumber", person.documentNumber())
                .param("firstNames", person.firstNames())
                .param("lastNames", person.lastNames())
                .param("clientId", person.clientId())
                .update(keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    @Override
    public boolean linkClient(int personId, int clientId) {
        int updatedRows = jdbc.sql("""
                UPDATE Persona
                SET client = :clientId
                WHERE idPersona = :personId AND client IS NULL
                """)
                .param("clientId", clientId)
                .param("personId", personId)
                .update();
        return updatedRows == 1;
    }
}
