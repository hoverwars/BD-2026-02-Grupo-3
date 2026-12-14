package com.grupo3.flights.service;

import java.time.YearMonth;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.grupo3.flights.model.PaymentRequest;

/** Input rules of the payment form. */
final class PaymentValidator {

    private static final Set<String> METHODS = Set.of("TARJETA_CREDITO", "TARJETA_DEBITO");
    private static final int MAXIMUM_HOLDER_LENGTH = 45;
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");
    private static final Pattern EXPIRY = Pattern.compile("(0[1-9]|1[0-2])/(\\d{2})");
    private static final Pattern CVV = Pattern.compile("\\d{3,4}");

    private PaymentValidator() {
    }

    /**
     * Checks a payment form and returns it with its texts trimmed and its card number without spaces.
     *
     * @throws BusinessException on the first invalid field
     */
    static PaymentRequest validate(PaymentRequest payment, YearMonth currentMonth) {
        if (payment == null) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, "payment");
        }
        String method = requireText(payment.method(), "method");
        if (!METHODS.contains(method)) {
            throw new BusinessException(ErrorCode.INVALID_PAYMENT_METHOD, "method");
        }
        String holder = requireText(payment.cardHolder(), "cardHolder");
        if (holder.length() > MAXIMUM_HOLDER_LENGTH) {
            throw new BusinessException(ErrorCode.FIELD_TOO_LONG, "cardHolder");
        }
        return new PaymentRequest(
                method,
                holder,
                requireCardNumber(payment.cardNumber()),
                requireExpiry(payment.expiry(), currentMonth),
                requireCvv(payment.cvv()));
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, field);
        }
        return value.strip();
    }

    private static String requireCardNumber(String value) {
        String number = requireText(value, "cardNumber").replace(" ", "");
        if (!CARD_NUMBER.matcher(number).matches() || !passesLuhn(number)) {
            throw new BusinessException(ErrorCode.INVALID_CARD_NUMBER, "cardNumber");
        }
        return number;
    }

    /** A card can be used until the end of its expiry month. */
    private static String requireExpiry(String value, YearMonth currentMonth) {
        String expiry = requireText(value, "expiry");
        Matcher matcher = EXPIRY.matcher(expiry);
        if (!matcher.matches()
                || YearMonth.of(2000 + Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(1)))
                        .isBefore(currentMonth)) {
            throw new BusinessException(ErrorCode.INVALID_CARD_EXPIRY, "expiry");
        }
        return expiry;
    }

    private static String requireCvv(String value) {
        String cvv = requireText(value, "cvv");
        if (!CVV.matcher(cvv).matches()) {
            throw new BusinessException(ErrorCode.INVALID_CVV, "cvv");
        }
        return cvv;
    }

    /** Check digit shared by all payment cards. */
    private static boolean passesLuhn(String number) {
        int sum = 0;
        for (int i = 0; i < number.length(); i++) {
            int digit = number.charAt(number.length() - 1 - i) - '0';
            if (i % 2 == 1) {
                digit = digit * 2 > 9 ? digit * 2 - 9 : digit * 2;
            }
            sum += digit;
        }
        return sum % 10 == 0;
    }
}
