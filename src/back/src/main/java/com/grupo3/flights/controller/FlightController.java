package com.grupo3.flights.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.DailyPrice;
import com.grupo3.flights.model.Itinerary;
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

    /** The journey bought at checkout: flight ids in travel order, separated by commas. */
    @GetMapping("/itineraries")
    public Itinerary itinerary(
            @RequestParam(
                    name = "flights",
                    required = false) List<Integer> flights) {

        return flightService.findItinerary(flights);
    }

    @GetMapping("/flights")
    public List<Itinerary> search(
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
                    required = false) String maxPrice,

            @RequestParam(
                    name = "sort",
                    required = false) String sort) {

        return flightService.search(
                origin, destination, date, maxPrice, sort);
    }

    @GetMapping("/flights/prices")
    public List<DailyPrice> prices(
            @RequestParam(name = "origin", required = false) String origin,
            @RequestParam(name = "destination", required = false) String destination,
            @RequestParam(name = "date", required = false) String date) {

        return flightService.findDailyPrices(origin, destination, date);
    }
}