package com.grupo3.flights.persistence;

import java.util.Optional;

import com.grupo3.flights.model.Person;

public interface PersonRepository {

    Optional<Person> findByDocumentNumber(String documentNumber);

    /** Stores a new person and returns the generated id. */
    int insert(Person person);

    /**
     * Attaches a client account to an existing person.
     *
     * @return false if the person already has one
     */
    boolean linkClient(int personId, int clientId);
}
