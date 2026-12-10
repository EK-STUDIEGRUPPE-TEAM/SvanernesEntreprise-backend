package com.example.svanernesentreprisebackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class   SecurityConfig {

    private final UserDetailsService userDetailsService;

    public SecurityConfig(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http){

        return http
                .csrf(Customizer -> Customizer.disable())
                // Vi bruger cors fordi vores frontend og backend er seperat
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(request -> request
                        // Kun ADMIN må oprette og se brugere
                        .requestMatchers("/api/admin/users/**").hasRole("ADMIN")
                        // Resten af admin-siden må både ADMIN og MEDARBEJDER se
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "MEDARBEJDER")
                        .anyRequest().permitAll())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    // Bruger BCrypt til at kryptere vores password. Hashes 12 gange
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(12);
    }



}
