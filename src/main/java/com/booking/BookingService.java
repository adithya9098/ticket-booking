package com.booking;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {
    private final SeatRepo seats;
    public BookingService(SeatRepo seats) { this.seats = seats; }

    @Transactional
    public Seat book(Long seatId, String user) {
        Seat seat = seats.findForUpdate(seatId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (seat.bookedBy != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seat already booked");
        seat.bookedBy = user;
        return seat;
    }

    @Transactional
    public void cancel(Long seatId, String user, boolean admin) {
        Seat seat = seats.findForUpdate(seatId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        // ownership check: users may cancel only their own booking
        if (!admin && !user.equals(seat.bookedBy))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        seat.bookedBy = null;
    }
}
