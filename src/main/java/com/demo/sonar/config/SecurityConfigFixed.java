package com.demo.sonar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SecurityConfig - VERSION CORRIGÉE (branche fix).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfigFixed {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ✅ FIX S4502: CSRF activé (par défaut avec Spring Security)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/api/products/**").permitAll()
                .requestMatchers("/api/users/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            // ✅ FIX S5122: frameOptions sécurisé (SAMEORIGIN pour H2 console)
            .headers(headers -> headers
                .frameOptions(fo -> fo.sameOrigin())
            )
            .httpBasic(basic -> {});

        return http.build();
    }

    // ✅ FIX S2068: BCrypt pour encoder les mots de passe
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        // ✅ FIX S2068: mots de passe encodés, lus depuis la config (ici simulé)
        UserDetails admin = User.builder()
                .username("admin")
                .password(encoder.encode("adminSecurePass!2024"))
                .roles("ADMIN")
                .build();

        UserDetails user = User.builder()
                .username("user")
                .password(encoder.encode("userSecurePass!2024"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }
}
