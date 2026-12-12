package com.grupo3.flights.service;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.model.Client;
import com.grupo3.flights.model.ClientProfile;
import com.grupo3.flights.model.Person;
import com.grupo3.flights.persistence.ClientRepository;
import com.grupo3.flights.persistence.PersonRepository;

@Service
public class DefaultClientService implements ClientService {

    static final int MINIMUM_AGE = 18;
    static final int MINIMUM_PASSWORD_LENGTH = 8;
    /** BCrypt ignores everything past this many bytes. */
    static final int MAXIMUM_PASSWORD_BYTES = 72;
    static final int MAXIMUM_TEXT_LENGTH = 45;
    static final int MAXIMUM_EMAIL_LENGTH = 254;

    private static final LocalDate EARLIEST_BIRTH_DATE = LocalDate.of(1900, 1, 1);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    private final ClientRepository clients;
    private final PersonRepository persons;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public DefaultClientService(ClientRepository clients, PersonRepository persons,
            PasswordEncoder passwordEncoder, Clock clock) {
        this.clients = clients;
        this.persons = persons;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ClientProfile register(ClientRegistration registration) {
        String documentNumber = requireText(registration.documentNumber(), "documentNumber", MAXIMUM_TEXT_LENGTH);
        String firstNames = requireText(registration.firstNames(), "firstNames", MAXIMUM_TEXT_LENGTH);
        String lastNames = requireText(registration.lastNames(), "lastNames", MAXIMUM_TEXT_LENGTH);
        LocalDate birthDate = requireAdult(registration.birthDate());
        String email = requireEmail(registration.email());
        String password = requirePassword(registration.password());

        if (clients.findByEmail(email).isPresent()) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_USED, "email");
        }

        // A person already known (a pilot, a staff member...) may open an account, provided the
        // names match and they have none yet.
        Optional<Person> knownPerson = persons.findByDocumentNumber(documentNumber);
        if (knownPerson.isPresent() && !canReceiveAccount(knownPerson.get(), firstNames, lastNames)) {
            throw documentAlreadyUsed();
        }

        int clientId = insertClient(new Client(null, birthDate, email, passwordEncoder.encode(password)));

        if (knownPerson.isPresent()) {
            Person person = knownPerson.get();
            if (!persons.linkClient(person.id(), clientId)) {
                throw documentAlreadyUsed();
            }
            return new ClientProfile(clientId, email, person.firstNames(), person.lastNames());
        }
        insertPerson(new Person(null, documentNumber, firstNames, lastNames, clientId));
        return new ClientProfile(clientId, email, firstNames, lastNames);
    }

    @Override
    public ClientProfile login(String email, String password) {
        if (isBlank(email)) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, "email");
        }
        if (isBlank(password)) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, "password");
        }
        // Same error for an unknown email and a wrong password.
        return clients.findByEmail(normalizeEmail(email))
                .filter(client -> !isTooLong(password) && passwordEncoder.matches(password, client.passwordHash()))
                .flatMap(client -> clients.findProfileById(client.id()))
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));
    }

    @Override
    public Optional<ClientProfile> findById(int clientId) {
        return clients.findProfileById(clientId);
    }

    /** The checks above can be passed by two concurrent sign-ups: the database has the last word. */
    private int insertClient(Client client) {
        try {
            return clients.insert(client);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_USED, "email");
        }
    }

    private void insertPerson(Person person) {
        try {
            persons.insert(person);
        } catch (DuplicateKeyException e) {
            throw documentAlreadyUsed();
        }
    }

    private static boolean canReceiveAccount(Person person, String firstNames, String lastNames) {
        return person.clientId() == null
                && person.firstNames().strip().equalsIgnoreCase(firstNames)
                && person.lastNames().strip().equalsIgnoreCase(lastNames);
    }

    private static BusinessException documentAlreadyUsed() {
        return new BusinessException(ErrorCode.DOCUMENT_ALREADY_USED, "documentNumber");
    }

    private static String requireText(String value, String field, int maximumLength) {
        if (isBlank(value)) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, field);
        }
        String text = value.strip();
        if (text.length() > maximumLength) {
            throw new BusinessException(ErrorCode.FIELD_TOO_LONG, field);
        }
        return text;
    }

    private LocalDate requireAdult(LocalDate birthDate) {
        if (birthDate == null) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, "birthDate");
        }
        LocalDate today = LocalDate.now(clock);
        if (birthDate.isBefore(EARLIEST_BIRTH_DATE) || birthDate.isAfter(today)) {
            throw new BusinessException(ErrorCode.INVALID_BIRTH_DATE, "birthDate");
        }
        if (birthDate.isAfter(today.minusYears(MINIMUM_AGE))) {
            throw new BusinessException(ErrorCode.UNDERAGE, "birthDate");
        }
        return birthDate;
    }

    private static String requireEmail(String value) {
        String email = normalizeEmail(requireText(value, "email", MAXIMUM_EMAIL_LENGTH));
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new BusinessException(ErrorCode.INVALID_EMAIL, "email");
        }
        return email;
    }

    private static String requirePassword(String password) {
        if (isBlank(password)) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, "password");
        }
        if (password.length() < MINIMUM_PASSWORD_LENGTH) {
            throw new BusinessException(ErrorCode.PASSWORD_TOO_SHORT, "password");
        }
        if (isTooLong(password)) {
            throw new BusinessException(ErrorCode.PASSWORD_TOO_LONG, "password");
        }
        return password;
    }

    private static boolean isTooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAXIMUM_PASSWORD_BYTES;
    }

    private static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
