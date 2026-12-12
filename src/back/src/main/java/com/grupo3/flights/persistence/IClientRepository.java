package com.grupo3.flights.persistence;

import java.util.Optional;

import com.grupo3.flights.model.ClientEntity;
import com.grupo3.flights.model.ClientProfileEntity;

public interface IClientRepository {

    Optional<ClientEntity> findByEmail(String email);

    Optional<ClientProfileEntity> findProfileById(int clientId);

    /** Stores a new client and returns the generated id. */
    int insert(ClientEntity client);
}
