package com.booking;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        return http.csrf(c -> c.disable())
            .authorizeHttpRequests(a -> a
                .requestMatchers("/", "/index.html", "/register", "/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/events/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            // plain 401 so the browser shows no login popup
            .httpBasic(b -> b.authenticationEntryPoint((req, res, ex) -> res.sendError(401)))
            .build();
    }

    @Bean
    PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService userDetails(UserRepo users) {
        return name -> users.findById(name)
            .map(u -> User.withUsername(u.username).password(u.password)
                .roles(u.role == null ? "USER" : u.role).build())
            .orElseThrow(() -> new UsernameNotFoundException(name));
    }
}
