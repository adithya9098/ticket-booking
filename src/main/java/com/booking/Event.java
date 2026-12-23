package com.booking;

import jakarta.persistence.*;

@Entity
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public String name;
    protected Event() {}
    public Event(String name) { this.name = name; }
}
