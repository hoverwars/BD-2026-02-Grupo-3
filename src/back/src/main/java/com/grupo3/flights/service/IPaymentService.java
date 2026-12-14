package com.grupo3.flights.service;

import java.math.BigDecimal;

import com.grupo3.flights.model.PaymentRequest;

public interface IPaymentService {

    /** Takes the amount from the card, or throws a {@link BusinessException}. */
    void charge(PaymentRequest payment, BigDecimal amount);
}
