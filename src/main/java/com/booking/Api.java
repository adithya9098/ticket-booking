package com.booking;

import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class Api {
    record Register(String username, String password) {}
    record SeatView(Long id, int number, boolean available) {}

    private final EventRepo events;
    private final SeatRepo seats;
    private final UserRepo users;
    private final BookingService bookings;
    private final PasswordEncoder encoder;

    public Api(EventRepo events, SeatRepo seats, UserRepo users, BookingService bookings, PasswordEncoder encoder) {
        this.events = events; this.seats = seats; this.users = users;
        this.bookings = bookings; this.encoder = encoder;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    void register(@RequestBody Register r) {
        if (r.username() == null || r.username().isBlank() || r.password() == null || r.password().length() < 8)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if (users.existsById(r.username())) throw new ResponseStatusException(HttpStatus.CONFLICT);
        users.save(new AppUser(r.username(), encoder.encode(r.password()), "USER"));
    }

    @GetMapping("/events")
    List<Event> events() { return events.findAll(); }

    @GetMapping("/events/{id}/seats")
    List<SeatView> seatMap(@PathVariable Long id) {
        return seats.findByEventIdOrderByNumber(id).stream()
            .map(s -> new SeatView(s.id, s.number, s.bookedBy == null)).toList();
    }

    @PostMapping("/seats/{id}/book")
    Seat book(@PathVariable Long id, Principal user) { return bookings.book(id, user.getName()); }
}
