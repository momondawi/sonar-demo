package com.demo.sonar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * User entity - VERSION CORRIGÉE (branche fix).
 */
@Entity
@Table(name = "users")
public class UserFixed implements Serializable {

    // ✅ FIX S2057: serialVersionUID présent
    @Serial
    private static final long serialVersionUID = 1L;

    // ✅ FIX S2696: constante finale (immutable)
    public static final String DEFAULT_ROLE = "USER";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 50)
    private String username;

    // ✅ FIX S2068: plus de mot de passe en dur
    private String password;

    @Email
    private String email;

    private String role;

    // ✅ FIX S2789: java.time au lieu de java.util.Date
    private LocalDateTime createdAt;

    // ✅ FIX S1068: champ inutile supprimé

    public UserFixed() {
        this.createdAt = LocalDateTime.now();
        this.role = DEFAULT_ROLE;
    }

    public UserFixed(String username, String email) {
        this();
        this.username = username;
        this.email = email;
    }

    // ✅ FIX S1206: equals() ET hashCode() présents
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof UserFixed other)) return false;
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
