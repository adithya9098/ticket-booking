package com.booking;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface SeatRepo extends JpaRepository<Seat, Long> {
    List<Seat> findByEventIdOrderByNumber(Long eventId);
    List<Seat> findByBookedBy(String bookedBy);
    List<Seat> findByBookedByNotNull();
    long countByEventId(Long eventId);
    long countByEventIdAndBookedByNotNull(Long eventId);

    // SELECT ... FOR UPDATE: other bookings of this seat wait until we commit
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Seat s where s.id = :id")
    Optional<Seat> findForUpdate(Long id);
}
