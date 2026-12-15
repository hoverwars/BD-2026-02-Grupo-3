package com.grupo3.flights.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.model.LuggageRequest;
import com.grupo3.flights.persistence.ILuggageRepository;

@Service
public class LuggageService implements ILuggageService {

    private final ILuggageRepository repository;

    public LuggageService(ILuggageRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void addToTicket(
            int ticketId,
            List<LuggageRequest> luggage) {

        if (luggage == null || luggage.isEmpty()) {
            return;
        }

        // Validate all luggage before inserting.
        for (LuggageRequest item : luggage) {
            validate(item);
        }

        for (LuggageRequest item : luggage) {
            repository.insert(
                    UUID.randomUUID().toString(),
                    ticketId,
                    item
            );
        }
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void removeFromTicket(int ticketId) {
        repository.deleteByTicket(ticketId);
    }

    private void validate(LuggageRequest item) {

        if (item == null
                || item.type() == null
                || !positive(item.weight())
                || !positive(item.length())
                || !positive(item.width())
                || !positive(item.height())) {

            throw invalidLuggage();
        }

        boolean valid = switch (item.type()) {

            case "cabina" ->
                    atMost(item.weight(), 10)
                            && atMost(item.length(), 55)
                            && atMost(item.width(), 35)
                            && atMost(item.height(), 25);

            case "bodega" ->
                    atMost(item.weight(), 23)
                            && atMost(
                            item.length()
                                    .add(item.width())
                                    .add(item.height()),
                            158
                    );

            default -> false;
        };

        if (!valid) {
            throw invalidLuggage();
        }
    }

    private boolean positive(BigDecimal value) {
        return value != null && value.signum() > 0;
    }

    private boolean atMost(
            BigDecimal value, int maximum) {

        return value.compareTo(
                BigDecimal.valueOf(maximum)) <= 0;
    }

    private BusinessException invalidLuggage() {
        return new BusinessException(
                ErrorCode.INVALID_LUGGAGE,
                "luggage"
        );
    }
}