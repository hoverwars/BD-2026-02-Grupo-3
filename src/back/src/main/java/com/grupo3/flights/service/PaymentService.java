package com.grupo3.flights.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.grupo3.flights.model.PaymentRequest;

/** Fake payment gateway: no money moves. Every card is accepted but {@value #DECLINED_CARD}. */
@Service
public class PaymentService implements IPaymentService {

    static final String DECLINED_CARD = "4000000000000002";

    @Override
    public void charge(PaymentRequest payment, BigDecimal amount) {
        if (DECLINED_CARD.equals(payment.cardNumber())) {
            throw new BusinessException(ErrorCode.PAYMENT_DECLINED);
        }
    }
}
