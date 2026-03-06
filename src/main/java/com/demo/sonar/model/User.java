package com.demo.sonar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;
import java.util.Date;

/**
 * User entity - intentionally contains several code smells and bugs for SonarQube demo.
 */
@Entity
@Table(name = "users")
public class User implements Serializable {

    // 🐛 BUG: serialVersionUID manquant (Sonar: S2057)
    // 🔴 VULNERABILITY: champ statique mutable public (Sonar: S2696)
    public static String DEFAULT_ROLE = "USER";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String username;

    // 🔴 SECURITY HOTSPOT: mot de passe stocké en clair (Sonar: S2068)
    private String password = "admin123";

    @Email
    private String email;

    private String role;

    // 🐛 CODE SMELL: utilisation de java.util.Date au lieu de java.time (Sonar: S2789)
    private Date createdAt;

    // 🐛 CODE SMELL: champ non utilisé (Sonar: S1068)
    private String unusedField;

    // Constructeur vide requis par JPA
    public User() {
        this.createdAt = new Date();
        this.role = DEFAULT_ROLE;
    }

    public User(String username, String email) {
        this();
        this.username = username;
        this.email = email;
    }

    // 🐛 CODE SMELL: equals() sans hashCode() (Sonar: S1206)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (!(obj instanceof User)) return false;
        User other = (User) obj;
        return this.id != null && this.id.equals(other.id);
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

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
