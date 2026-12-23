package com.booking;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DashboardApi {
    record Me(String username, boolean admin) {}
    record NewEvent(String name, int seats) {}
    record Stats(String event, long booked, long total) {}

    private final EventRepo events;
    private final SeatRepo seats;
    private final BookingService bookings;

    public DashboardApi(EventRepo events, SeatRepo seats, BookingService bookings) {
        this.events = events; this.seats = seats; this.bookings = bookings;
    }

    private static boolean isAdmin(Authentication a) {
        return a.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_ADMIN"));
    }

    @GetMapping("/me")
    Me me(Authentication a) { return new Me(a.getName(), isAdmin(a)); }

    @GetMapping("/me/bookings")
    List<Seat> mine(Authentication a) { return seats.findByBookedBy(a.getName()); }

    @DeleteMapping("/seats/{id}/book")
    void cancel(@PathVariable Long id, Authentication a) { bookings.cancel(id, a.getName(), isAdmin(a)); }

    @GetMapping("/admin/stats")
    List<Stats> stats() {
        return events.findAll().stream()
            .map(e -> new Stats(e.name, seats.countByEventIdAndBookedByNotNull(e.id), seats.countByEventId(e.id)))
            .toList();
    }

    @GetMapping("/admin/bookings")
    List<Seat> all() { return seats.findByBookedByNotNull(); }

    @PostMapping("/admin/events")
    Event create(@RequestBody NewEvent n) {
        if (n.name() == null || n.name().isBlank() || n.seats() < 1 || n.seats() > 500)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Event e = events.save(new Event(n.name()));
        for (int i = 1; i <= n.seats(); i++) seats.save(new Seat(e.id, i));
        return e;
    }
}
