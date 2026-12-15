package com.grupo3.flights.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.FlightDetails;
import com.grupo3.flights.model.FlightSearchResult;
import com.grupo3.flights.service.IFlightService;

@RestController
@RequestMapping("/api")
public class FlightController {

    private final IFlightService flightService;

    public FlightController(IFlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping("/airports")
    public List<Airport> airports() {
        return flightService.findAirports();
    }

    @GetMapping("/flights/{flightId}")
    public FlightDetails flight(@PathVariable("flightId") int flightId) {
        return flightService.findById(flightId);
    }

    @GetMapping("/flights")
    public List<FlightSearchResult> search(
            @RequestParam(
                    name = "origin",
                    required = false) String origin,

            @RequestParam(
                    name = "destination",
                    required = false) String destination,

            @RequestParam(
                    name = "date",
                    required = false) String date,

            @RequestParam(
                    name = "maxPrice",
                    required = false) String maxPrice) {

        return flightService.search(
                origin, destination, date, maxPrice);
    }
}