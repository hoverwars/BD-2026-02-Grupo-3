package com.grupo3.flights.persistence;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.grupo3.flights.model.LuggageRequest;

@Repository
public class JdbcLuggageRepository
        implements ILuggageRepository {

    private final JdbcClient jdbc;

    public JdbcLuggageRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insert(
            String luggageNumber,
            int ticketId,
            LuggageRequest luggage) {

        jdbc.sql("""
                INSERT INTO Maleta (
                    numeroMaleta,
                    tipo,
                    peso,
                    largo,
                    ancho,
                    altura,
                    boleto
                )
                VALUES (
                    :number,
                    :type,
                    :weight,
                    :length,
                    :width,
                    :height,
                    :ticketId
                )
                """)
                .param("number", luggageNumber)
                .param("type", luggage.type())
                .param("weight", luggage.weight())
                .param("length", luggage.length())
                .param("width", luggage.width())
                .param("height", luggage.height())
                .param("ticketId", ticketId)
                .update();
    }

    @Override
    public void deleteByTicket(int ticketId) {
        jdbc.sql("DELETE FROM Maleta WHERE boleto = :ticketId")
                .param("ticketId", ticketId)
                .update();
    }
}