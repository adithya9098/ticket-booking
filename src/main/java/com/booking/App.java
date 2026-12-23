package com.booking;

import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class App {
    public static void main(String[] args) { SpringApplication.run(App.class, args); }

    // admin is created only when the ADMIN_PASSWORD environment variable is set
    @Bean
    CommandLineRunner admin(UserRepo users, PasswordEncoder encoder,
                            @Value("${ADMIN_PASSWORD:}") String password) {
        return args -> {
            if (!password.isBlank())
                users.save(new AppUser("admin", encoder.encode(password), "ADMIN"));
        };
    }

    @Bean
    CommandLineRunner seed(EventRepo events, SeatRepo seats) {
        return args -> {
            if (events.count() > 0) return;
            Event e = events.save(new Event("Tech Fest 2027"));
            for (int i = 1; i <= 20; i++) seats.save(new Seat(e.id, i));
        };
    }
}
