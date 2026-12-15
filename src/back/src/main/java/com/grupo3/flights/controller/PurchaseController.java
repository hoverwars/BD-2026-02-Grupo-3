package com.grupo3.flights.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.grupo3.flights.model.ClientFlights;
import com.grupo3.flights.model.FrequentDestination;
import com.grupo3.flights.model.PurchaseReceipt;
import com.grupo3.flights.model.PurchaseRequest;
import com.grupo3.flights.model.PurchaseSummary;
import com.grupo3.flights.service.IPurchaseService;

/** Ticket purchases and cancellations of the logged-in client. */
@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final IPurchaseService purchaseService;

    public PurchaseController(IPurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @GetMapping
    public ClientFlights flights(HttpServletRequest request) {
        return purchaseService.findFlights(ClientSession.requireClientId(request));
    }

    @GetMapping("/summary")
    public PurchaseSummary summary(HttpServletRequest request) {
        return purchaseService.summarize(ClientSession.requireClientId(request));
    }

    @GetMapping("/frequent-destinations")
    public List<FrequentDestination> frequentDestinations(HttpServletRequest request) {
        return purchaseService.findFrequentDestinations(ClientSession.requireClientId(request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseReceipt purchase(@RequestBody PurchaseRequest purchase, HttpServletRequest request) {
        return purchaseService.purchase(ClientSession.requireClientId(request), purchase);
    }

    @DeleteMapping("/{ticketId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable int ticketId, HttpServletRequest request) {
        purchaseService.cancel(ClientSession.requireClientId(request), ticketId);
    }
}
