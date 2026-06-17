package com.example.ewdj_project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Publiek toegankelijk
                        .requestMatchers("/login**", "/registreer**", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/teams/top10", "/top10").permitAll()
                        .requestMatchers("/api/**").permitAll()
                        .requestMatchers("/", "/wedstrijden", "/wedstrijden/**", "/error").permitAll()
                        // Enkel voor admins
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // De rest: ingelogd (USER of ADMIN)
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/wedstrijden", true)
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/403")
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/wedstrijden")
                        .permitAll()
                );

        return http.build();
    }
}