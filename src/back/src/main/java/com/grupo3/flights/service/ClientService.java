package com.grupo3.flights.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.model.ClientEntity;
import com.grupo3.flights.model.ClientProfile;
import com.grupo3.flights.model.ClientProfileEntity;
import com.grupo3.flights.model.ClientRegistration;
import com.grupo3.flights.model.PersonEntity;
import com.grupo3.flights.persistence.IClientRepository;
import com.grupo3.flights.persistence.IPersonRepository;

@Service
public class ClientService implements IClientService {

    private final IClientRepository clients;
    private final IPersonRepository persons;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public ClientService(IClientRepository clients, IPersonRepository persons,
            PasswordEncoder passwordEncoder, Clock clock) {
        this.clients = clients;
        this.persons = persons;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ClientProfile register(ClientRegistration form) {
        ClientRegistration registration = ClientValidator.validateRegistration(form, LocalDate.now(clock));

        if (clients.findByEmail(registration.email()).isPresent()) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_USED, "email");
        }

        // A person already known (a pilot, a staff member...) may open an account.
        Optional<PersonEntity> knownPerson = persons.findByDocumentNumber(registration.documentNumber());
        if (knownPerson.isPresent() && !ClientValidator.canReceiveAccount(knownPerson.get(), registration)) {
            throw documentAlreadyUsed();
        }

        int clientId = insertClient(new ClientEntity(null, registration.birthDate(), registration.email(),
                passwordEncoder.encode(registration.password())));

        if (knownPerson.isPresent()) {
            PersonEntity person = knownPerson.get();
            if (!persons.linkClient(person.id(), clientId)) {
                throw documentAlreadyUsed();
            }
            return new ClientProfile(clientId, registration.email(), person.firstNames(), person.lastNames());
        }
        insertPerson(new PersonEntity(null, registration.documentNumber(), registration.firstNames(),
                registration.lastNames(), clientId));
        return new ClientProfile(clientId, registration.email(), registration.firstNames(),
                registration.lastNames());
    }

    @Override
    public ClientProfile login(String email, String password) {
        ClientValidator.validateCredentials(email, password);
        // Same error for an unknown email and a wrong password.
        return clients.findByEmail(ClientValidator.normalizeEmail(email))
                .filter(client -> !ClientValidator.isPasswordTooLong(password)
                        && passwordEncoder.matches(password, client.passwordHash()))
                .flatMap(client -> findById(client.id()))
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));
    }

    @Override
    public Optional<ClientProfile> findById(int clientId) {
        return clients.findProfileById(clientId).map(ClientService::toProfile);
    }

    /** The checks above can be passed by two concurrent sign-ups: the database has the last word. */
    private int insertClient(ClientEntity client) {
        try {
            return clients.insert(client);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_USED, "email");
        }
    }

    private void insertPerson(PersonEntity person) {
        try {
            persons.insert(person);
        } catch (DuplicateKeyException e) {
            throw documentAlreadyUsed();
        }
    }

    private static ClientProfile toProfile(ClientProfileEntity entity) {
        return new ClientProfile(entity.id(), entity.email(), entity.firstNames(), entity.lastNames());
    }

    private static BusinessException documentAlreadyUsed() {
        return new BusinessException(ErrorCode.DOCUMENT_ALREADY_USED, "documentNumber");
    }
}
