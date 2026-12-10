package com.example.airportManager.exception;

/**
 * Raised when a booking is attempted against a flight that has already reached its
 * aircraft's seating capacity. Kept distinct from the "no aircraft assigned" case, which
 * is a data-integrity problem rather than a business "fully booked" condition.
 */
public class FlightFullException extends ConflictException {
    public FlightFullException(String flightCode) {
        super("Flight " + flightCode + " is fully booked");
    }
}
