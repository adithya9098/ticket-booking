package com.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.*;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BookingConcurrencyTest {
    @Autowired BookingService service;
    @Autowired SeatRepo seats;

    @Test
    void onlyOneOfFiftyUsersGetsTheSeat() throws Exception {
        Long id = seats.save(new Seat(999L, 1)).id;
        var start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(50)) {
            var results = IntStream.range(0, 50).mapToObj(i -> pool.submit(() -> {
                start.await();
                try { service.book(id, "user" + i); return true; }
                catch (org.springframework.web.server.ResponseStatusException e) { return false; }
            })).toList();
            start.countDown();
            int wins = 0;
            for (var r : results) if (r.get()) wins++;
            assertEquals(1, wins);
        }
    }
}
