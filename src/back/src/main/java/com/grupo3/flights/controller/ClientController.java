package com.grupo3.flights.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.grupo3.flights.model.ClientProfile;
import com.grupo3.flights.model.ClientRegistration;
import com.grupo3.flights.model.LoginRequest;
import com.grupo3.flights.service.IClientService;

/** Client accounts. The logged-in client is remembered in the HTTP session. */
@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final IClientService clientService;

    public ClientController(IClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientProfile register(@RequestBody ClientRegistration registration, HttpServletRequest request) {
        ClientProfile client = clientService.register(registration);
        ClientSession.open(request, client.id());
        return client;
    }

    @PostMapping("/login")
    public ClientProfile login(@RequestBody LoginRequest login, HttpServletRequest request) {
        ClientProfile client = clientService.login(login.email(), login.password());
        ClientSession.open(request, client.id());
        return client;
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    @GetMapping("/me")
    public ClientProfile me(HttpServletRequest request) {
        return clientService.findById(ClientSession.requireClientId(request))
                .orElseThrow(NotAuthenticatedException::new);
    }
}
