package com.booking;

import jakarta.persistence.*;

@Entity
public class AppUser {
    @Id public String username;
    public String password;
    public String role;   // USER or ADMIN
    protected AppUser() {}
    public AppUser(String username, String password, String role) {
        this.username = username; this.password = password; this.role = role;
    }
}
