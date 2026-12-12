package com.grupo3.flights.persistence;

import java.util.Optional;

import com.grupo3.flights.model.PersonEntity;

public interface IPersonRepository {

    Optional<PersonEntity> findByDocumentNumber(String documentNumber);

    /** Stores a new person and returns the generated id. */
    int insert(PersonEntity person);

    /**
     * Attaches a client account to an existing person.
     *
     * @return false if the person already has one
     */
    boolean linkClient(int personId, int clientId);
}
