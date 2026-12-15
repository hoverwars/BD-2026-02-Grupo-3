package com.grupo3.flights.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** The HTTP session remembering the logged-in client. */
final class ClientSession {

    private static final String CLIENT_ID = "clientId";

    private ClientSession() {
    }

    static void open(HttpServletRequest request, int clientId) {
        HttpSession session = request.getSession();
        // New id on login, so an id planted before it cannot be reused.
        request.changeSessionId();
        session.setAttribute(CLIENT_ID, clientId);
    }

    /** @throws NotAuthenticatedException if nobody is logged in */
    static int requireClientId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute(CLIENT_ID) instanceof Integer clientId)) {
            throw new NotAuthenticatedException();
        }
        return clientId;
    }
}
