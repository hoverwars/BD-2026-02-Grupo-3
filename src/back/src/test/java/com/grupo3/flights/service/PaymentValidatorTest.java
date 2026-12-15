package com.grupo3.flights.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.YearMonth;

import org.junit.jupiter.api.Test;

import com.grupo3.flights.model.PaymentRequest;

class PaymentValidatorTest {

    private static final YearMonth NOW = YearMonth.of(2026, 12);

    @Test
    void trimsTheTextsAndRemovesTheSpacesOfTheCardNumber() {
        PaymentRequest payment = validate("TARJETA_DEBITO", " Ana Gomez ", "4242 4242 4242 4242", "12/26", "123");

        assertThat(payment.cardHolder()).isEqualTo("Ana Gomez");
        assertThat(payment.cardNumber()).isEqualTo("4242424242424242");
    }

    @Test
    void rejectsInvalidFields() {
        assertRejected(ErrorCode.INVALID_PAYMENT_METHOD, "method",
                "EFECTIVO", "Ana", "4242424242424242", "12/26", "123");
        assertRejected(ErrorCode.REQUIRED_FIELD, "cardHolder",
                "TARJETA_CREDITO", " ", "4242424242424242", "12/26", "123");
        assertRejected(ErrorCode.FIELD_TOO_LONG, "cardHolder",
                "TARJETA_CREDITO", "A".repeat(46), "4242424242424242", "12/26", "123");
        // Right length, wrong check digit.
        assertRejected(ErrorCode.INVALID_CARD_NUMBER, "cardNumber",
                "TARJETA_CREDITO", "Ana", "4242424242424241", "12/26", "123");
        assertRejected(ErrorCode.INVALID_CARD_NUMBER, "cardNumber",
                "TARJETA_CREDITO", "Ana", "abcd", "12/26", "123");
        assertRejected(ErrorCode.INVALID_CARD_EXPIRY, "expiry",
                "TARJETA_CREDITO", "Ana", "4242424242424242", "11/26", "123");
        assertRejected(ErrorCode.INVALID_CARD_EXPIRY, "expiry",
                "TARJETA_CREDITO", "Ana", "4242424242424242", "13/27", "123");
        assertRejected(ErrorCode.INVALID_CVV, "cvv",
                "TARJETA_CREDITO", "Ana", "4242424242424242", "12/26", "12");
    }

    @Test
    void neverPrintsTheCard() {
        assertThat(new PaymentRequest("TARJETA_CREDITO", "Ana", "4242424242424242", "12/26", "123").toString())
                .doesNotContain("4242", "123", "Ana");
    }

    private static PaymentRequest validate(String method, String holder, String number, String expiry, String cvv) {
        return PaymentValidator.validate(new PaymentRequest(method, holder, number, expiry, cvv), NOW);
    }

    private static void assertRejected(ErrorCode code, String field, String method, String holder,
            String number, String expiry, String cvv) {
        assertThatThrownBy(() -> validate(method, holder, number, expiry, cvv))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.code()).isEqualTo(code);
                    assertThat(e.field()).isEqualTo(field);
                });
    }
}
