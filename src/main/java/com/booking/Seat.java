package com.booking;

import jakarta.persistence.*;

@Entity
public class Seat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public Long eventId;
    public int number;
    public String bookedBy;   // null means available
    protected Seat() {}
    public Seat(Long eventId, int number) { this.eventId = eventId; this.number = number; }
}
