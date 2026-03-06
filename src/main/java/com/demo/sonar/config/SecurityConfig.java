package com.demo.sonar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 🔴 VULNERABILITY: CSRF désactivé (Sonar: S4502)
            .csrf(AbstractHttpConfigurer::disable)
            // 🔴 VULNERABILITY: toutes les requêtes autorisées sans authentification (Sonar: S6269)
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            )
            // 🔴 SECURITY HOTSPOT: frameOptions désactivé (Sonar: S5122)
            .headers(headers -> headers.frameOptions(fo -> fo.disable()));

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // 🔴 VULNERABILITY: mot de passe en clair hardcodé (Sonar: S2068)
        UserDetails admin = User.withDefaultPasswordEncoder()
                .username("admin")
                .password("admin123")
                .roles("ADMIN")
                .build();

        UserDetails user = User.withDefaultPasswordEncoder()
                .username("user")
                .password("password")
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }
}
