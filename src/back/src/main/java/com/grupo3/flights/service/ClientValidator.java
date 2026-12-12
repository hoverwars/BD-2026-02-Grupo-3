package com.grupo3.flights.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Locale;
import java.util.regex.Pattern;

import com.grupo3.flights.model.ClientRegistration;
import com.grupo3.flights.model.PersonEntity;

/**
 * Input rules of client accounts. Rules that need the database, such as the uniqueness of an email,
 * stay in {@link ClientService}.
 */
final class ClientValidator {

    private static final int MINIMUM_AGE = 18;
    private static final int MINIMUM_PASSWORD_LENGTH = 8;
    /** BCrypt ignores everything past this many bytes. */
    private static final int MAXIMUM_PASSWORD_BYTES = 72;
    private static final int MAXIMUM_TEXT_LENGTH = 45;
    private static final int MAXIMUM_EMAIL_LENGTH = 254;

    private static final LocalDate EARLIEST_BIRTH_DATE = LocalDate.of(1900, 1, 1);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    private ClientValidator() {
    }

    /**
     * Checks a sign-up form and returns it with its texts trimmed and its email in lower case.
     *
     * @throws BusinessException on the first invalid field
     */
    static ClientRegistration validateRegistration(ClientRegistration registration, LocalDate today) {
        return new ClientRegistration(
                requireText(registration.documentNumber(), "documentNumber", MAXIMUM_TEXT_LENGTH),
                requireText(registration.firstNames(), "firstNames", MAXIMUM_TEXT_LENGTH),
                requireText(registration.lastNames(), "lastNames", MAXIMUM_TEXT_LENGTH),
                requireAdult(registration.birthDate(), today),
                requireEmail(registration.email()),
                requirePassword(registration.password()));
    }

    /** @throws BusinessException if a credential is missing */
    static void validateCredentials(String email, String password) {
        requireValue(email, "email");
        requireValue(password, "password");
    }

    /** Whether a known person may open this account: they have none yet and the names match. */
    static boolean canReceiveAccount(PersonEntity person, ClientRegistration registration) {
        return person.clientId() == null
                && person.firstNames().strip().equalsIgnoreCase(registration.firstNames())
                && person.lastNames().strip().equalsIgnoreCase(registration.lastNames());
    }

    static boolean isPasswordTooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAXIMUM_PASSWORD_BYTES;
    }

    static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static void requireValue(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, field);
        }
    }

    private static String requireText(String value, String field, int maximumLength) {
        requireValue(value, field);
        String text = value.strip();
        if (text.length() > maximumLength) {
            throw new BusinessException(ErrorCode.FIELD_TOO_LONG, field);
        }
        return text;
    }

    private static LocalDate requireAdult(LocalDate birthDate, LocalDate today) {
        if (birthDate == null) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, "birthDate");
        }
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
        requireValue(password, "password");
        if (password.length() < MINIMUM_PASSWORD_LENGTH) {
            throw new BusinessException(ErrorCode.PASSWORD_TOO_SHORT, "password");
        }
        if (isPasswordTooLong(password)) {
            throw new BusinessException(ErrorCode.PASSWORD_TOO_LONG, "password");
        }
        return password;
    }
}
