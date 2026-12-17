package ru.edu.pr03;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class BusinessTripService {
    private final List<BusinessTrip> trips = new ArrayList<>();

    public BusinessTrip create(String id, LocalDate start, LocalDate end) {
        BusinessTrip trip = new BusinessTrip(id, start, end);
        trips.add(trip);
        return trip;
    }

    public List<BusinessTrip> findByStatus(TripStatus status) {
        Objects.requireNonNull(status, "status is null");
        List<BusinessTrip> result = new ArrayList<>();
        for (BusinessTrip trip : trips) {
            if (trip.getStatus() == status) {
                result.add(trip);
            }
        }
        return List.copyOf(result);
    }

    public boolean addMinDuration(BusinessTrip trip) {
        Objects.requireNonNull(trip, "trip is null");
        return trip.getEnd().isAfter(trip.getStart());
    }
}
