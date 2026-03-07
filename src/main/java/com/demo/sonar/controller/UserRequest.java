package com.demo.sonar.controller;

/**
 * DTO pour les requêtes de création/modification d'utilisateur.
 * ✅ FIX: évite d'exposer l'entité JPA directement dans l'API
 */
public class UserRequest {
    private String username;
    private String email;
    private String password;
    private String role;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
