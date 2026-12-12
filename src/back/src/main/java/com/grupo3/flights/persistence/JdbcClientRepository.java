package com.grupo3.flights.persistence;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.grupo3.flights.model.ClientEntity;
import com.grupo3.flights.model.ClientProfileEntity;

@Repository
public class JdbcClientRepository implements IClientRepository {

    private final JdbcClient jdbc;

    public JdbcClientRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<ClientEntity> findByEmail(String email) {
        return jdbc.sql("""
                SELECT idCliente, fecha_nacimiento, correo, contrasena
                FROM Cliente
                WHERE correo = :email
                """)
                .param("email", email)
                .query((rs, rowNum) -> new ClientEntity(
                        rs.getInt("idCliente"),
                        rs.getObject("fecha_nacimiento", LocalDate.class),
                        rs.getString("correo"),
                        rs.getString("contrasena")))
                .optional();
    }

    @Override
    public Optional<ClientProfileEntity> findProfileById(int clientId) {
        return jdbc.sql("""
                SELECT Cliente.idCliente, Cliente.correo, Persona.nombres, Persona.apellidos
                FROM Cliente
                JOIN Persona ON Persona.client = Cliente.idCliente
                WHERE Cliente.idCliente = :clientId
                """)
                .param("clientId", clientId)
                .query((rs, rowNum) -> new ClientProfileEntity(
                        rs.getInt("idCliente"),
                        rs.getString("correo"),
                        rs.getString("nombres"),
                        rs.getString("apellidos")))
                .optional();
    }

    @Override
    public int insert(ClientEntity client) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO Cliente (fecha_nacimiento, correo, contrasena)
                VALUES (:birthDate, :email, :passwordHash)
                """)
                .param("birthDate", client.birthDate())
                .param("email", client.email())
                .param("passwordHash", client.passwordHash())
                .update(keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }
}
