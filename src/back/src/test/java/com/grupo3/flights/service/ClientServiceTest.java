package com.grupo3.flights.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.grupo3.flights.model.ClientEntity;
import com.grupo3.flights.model.ClientProfile;
import com.grupo3.flights.model.ClientProfileEntity;
import com.grupo3.flights.model.ClientRegistration;
import com.grupo3.flights.model.PersonEntity;
import com.grupo3.flights.persistence.IClientRepository;
import com.grupo3.flights.persistence.IPersonRepository;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    /** Today is 2026-06-15 for every test. */
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate ADULT = LocalDate.of(1990, 5, 17);

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);

    @Mock
    private IClientRepository clients;

    @Mock
    private IPersonRepository persons;

    private IClientService service;

    @BeforeEach
    void setUp() {
        service = new ClientService(clients, persons, encoder, CLOCK);
    }

    private static ClientRegistration registration(String email, String password, LocalDate birthDate) {
        return new ClientRegistration("CC-1", "Ana", "Gómez", birthDate, email, password);
    }

    private static ClientRegistration validRegistration() {
        return registration("ana@example.com", "s3cret-password", ADULT);
    }

    private static void assertRejected(Runnable action, ErrorCode code, String field) {
        BusinessException error = catchThrowableOfType(BusinessException.class, action::run);
        assertThat(error).as("expected %s", code).isNotNull();
        assertThat(error.code()).isEqualTo(code);
        assertThat(error.field()).isEqualTo(field);
    }

    private void assertRegistrationRejected(ClientRegistration registration, ErrorCode code, String field) {
        assertRejected(() -> service.register(registration), code, field);
        verify(clients, never()).insert(any());
    }

    @Test
    void registerStoresNormalizedDataAndAHashedPassword() {
        when(clients.insert(any())).thenReturn(7);

        ClientProfile profile = service.register(new ClientRegistration(
                " CC-1 ", " Ana ", " Gómez ", ADULT, "  Ana@Example.COM ", "s3cret-password"));

        assertThat(profile).isEqualTo(new ClientProfile(7, "ana@example.com", "Ana", "Gómez"));
        ArgumentCaptor<ClientEntity> client = ArgumentCaptor.forClass(ClientEntity.class);
        verify(clients).insert(client.capture());
        assertThat(client.getValue().email()).isEqualTo("ana@example.com");
        assertThat(client.getValue().passwordHash()).isNotEqualTo("s3cret-password");
        assertThat(encoder.matches("s3cret-password", client.getValue().passwordHash())).isTrue();
        verify(persons).insert(new PersonEntity(null, "CC-1", "Ana", "Gómez", 7));
    }

    @ParameterizedTest
    @CsvSource({
            "documentNumber, '',  Ana, Gómez",
            "firstNames,     CC-1, ' ', Gómez",
            "lastNames,      CC-1, Ana, ''",
    })
    void registerRequiresTextFields(String field, String document, String firstNames, String lastNames) {
        assertRegistrationRejected(
                new ClientRegistration(document, firstNames, lastNames, ADULT, "ana@example.com", "s3cret-password"),
                ErrorCode.REQUIRED_FIELD, field);
    }

    @Test
    void registerRejectsTooLongText() {
        assertRegistrationRejected(
                new ClientRegistration("1".repeat(46), "Ana", "Gómez", ADULT, "ana@example.com", "s3cret-password"),
                ErrorCode.FIELD_TOO_LONG, "documentNumber");
    }

    @ParameterizedTest
    @CsvSource({ "ana", "ana@example", "ana @example.com", "@example.com" })
    void registerRejectsInvalidEmail(String email) {
        assertRegistrationRejected(registration(email, "s3cret-password", ADULT), ErrorCode.INVALID_EMAIL, "email");
    }

    @Test
    void registerEnforcesPasswordLength() {
        assertRegistrationRejected(registration("ana@example.com", "1234567", ADULT),
                ErrorCode.PASSWORD_TOO_SHORT, "password");
        // 37 two-byte characters: 74 bytes.
        assertRegistrationRejected(registration("ana@example.com", "ñ".repeat(37), ADULT),
                ErrorCode.PASSWORD_TOO_LONG, "password");
    }

    @Test
    void registerAcceptsAClientWhoTurns18Today() {
        when(clients.insert(any())).thenReturn(7);

        service.register(registration("ana@example.com", "s3cret-password", LocalDate.of(2008, 6, 15)));

        verify(clients).insert(any());
    }

    @Test
    void registerRejectsAClientWhoTurns18Tomorrow() {
        assertRegistrationRejected(
                registration("ana@example.com", "s3cret-password", LocalDate.of(2008, 6, 16)),
                ErrorCode.UNDERAGE, "birthDate");
    }

    @ParameterizedTest
    @CsvSource({ "2027-01-01", "1899-12-31" })
    void registerRejectsImpossibleBirthDate(LocalDate birthDate) {
        assertRegistrationRejected(registration("ana@example.com", "s3cret-password", birthDate),
                ErrorCode.INVALID_BIRTH_DATE, "birthDate");
    }

    @Test
    void registerRejectsAnEmailAlreadyUsed() {
        when(clients.findByEmail("ana@example.com"))
                .thenReturn(Optional.of(new ClientEntity(1, ADULT, "ana@example.com", "hash")));

        assertRegistrationRejected(validRegistration(), ErrorCode.EMAIL_ALREADY_USED, "email");
    }

    @Test
    void registerReportsAnEmailTakenConcurrently() {
        when(clients.insert(any())).thenThrow(new DuplicateKeyException("uq_Cliente_correo"));

        assertRejected(() -> service.register(validRegistration()), ErrorCode.EMAIL_ALREADY_USED, "email");
    }

    @Test
    void registerLinksAKnownPersonWithMatchingNames() {
        when(persons.findByDocumentNumber("CC-1"))
                .thenReturn(Optional.of(new PersonEntity(3, "CC-1", "ANA", "gómez", null)));
        when(clients.insert(any())).thenReturn(7);
        when(persons.linkClient(3, 7)).thenReturn(true);

        ClientProfile profile = service.register(validRegistration());

        assertThat(profile).isEqualTo(new ClientProfile(7, "ana@example.com", "ANA", "gómez"));
        verify(persons, never()).insert(any());
    }

    @Test
    void registerRejectsAKnownPersonWithOtherNames() {
        when(persons.findByDocumentNumber("CC-1"))
                .thenReturn(Optional.of(new PersonEntity(3, "CC-1", "Luis", "Rojas", null)));

        assertRegistrationRejected(validRegistration(), ErrorCode.DOCUMENT_ALREADY_USED, "documentNumber");
        verify(persons, never()).linkClient(anyInt(), anyInt());
    }

    @Test
    void registerRejectsAPersonWhoAlreadyHasAnAccount() {
        when(persons.findByDocumentNumber("CC-1"))
                .thenReturn(Optional.of(new PersonEntity(3, "CC-1", "Ana", "Gómez", 1)));

        assertRegistrationRejected(validRegistration(), ErrorCode.DOCUMENT_ALREADY_USED, "documentNumber");
    }

    @Test
    void loginReturnsTheProfile() {
        ClientProfile profile = new ClientProfile(7, "ana@example.com", "Ana", "Gómez");
        when(clients.findByEmail("ana@example.com")).thenReturn(Optional.of(
                new ClientEntity(7, ADULT, "ana@example.com", encoder.encode("s3cret-password"))));
        when(clients.findProfileById(7)).thenReturn(
                Optional.of(new ClientProfileEntity(7, "ana@example.com", "Ana", "Gómez")));

        assertThat(service.login(" ANA@example.com ", "s3cret-password")).isEqualTo(profile);
    }

    @Test
    void loginGivesTheSameErrorForAWrongPasswordAndAnUnknownEmail() {
        when(clients.findByEmail("ana@example.com")).thenReturn(Optional.of(
                new ClientEntity(7, ADULT, "ana@example.com", encoder.encode("s3cret-password"))));
        when(clients.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertRejected(() -> service.login("ana@example.com", "wrong-password"),
                ErrorCode.INVALID_CREDENTIALS, null);
        assertRejected(() -> service.login("nobody@example.com", "s3cret-password"),
                ErrorCode.INVALID_CREDENTIALS, null);
    }

    @Test
    void loginRequiresBothFields() {
        assertRejected(() -> service.login(" ", "s3cret-password"), ErrorCode.REQUIRED_FIELD, "email");
        assertRejected(() -> service.login("ana@example.com", null), ErrorCode.REQUIRED_FIELD, "password");
    }
}
