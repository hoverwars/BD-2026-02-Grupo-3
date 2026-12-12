package com.grupo3.flights.persistence;

import java.util.Optional;

import com.grupo3.flights.model.Client;
import com.grupo3.flights.model.ClientProfile;

public interface ClientRepository {

    Optional<Client> findByEmail(String email);

    Optional<ClientProfile> findProfileById(int clientId);

    /** Stores a new client and returns the generated id. */
    int insert(Client client);
}
