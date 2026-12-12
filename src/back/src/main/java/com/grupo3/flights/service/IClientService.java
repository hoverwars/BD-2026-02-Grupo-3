package com.grupo3.flights.service;

import java.util.Optional;

import com.grupo3.flights.model.ClientProfile;
import com.grupo3.flights.model.ClientRegistration;

public interface IClientService {

    /** Creates a client account, or throws a {@link BusinessException}. */
    ClientProfile register(ClientRegistration registration);

    /** Checks the credentials, or throws a {@link BusinessException}. */
    ClientProfile login(String email, String password);

    Optional<ClientProfile> findById(int clientId);
}
