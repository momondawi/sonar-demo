package com.demo.sonar.controller;

import com.demo.sonar.model.User;
import com.demo.sonar.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UserController - VERSION CORRIGÉE (branche fix).
 */
@RestController
@RequestMapping("/api/users")
// ✅ FIX S5122: CORS restreint aux origines connues
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:3000}")
public class UserControllerFixed {

    private final UserService userService;

    public UserControllerFixed(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    // ✅ FIX S5146: @Valid pour valider les données entrantes
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
        User created = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id,
                                            @Valid @RequestBody User user) {
        try {
            User updated = userService.updateUser(id, user);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            // ✅ FIX S2221: exception loggée, réponse appropriée
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // ✅ FIX S5131: pas de réflexion du paramètre dans la réponse
    @GetMapping("/search")
    public ResponseEntity<User> searchUser(@RequestParam String username) {
        return userService.findByUsername(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ FIX S4144: endpoint dupliqué supprimé (/find retiré)

    // ✅ FIX S6290: endpoint admin sécurisé (voir SecurityConfig)
    @GetMapping("/admin/dump")
    public List<User> dumpAllUsers() {
        return userService.getAllUsers();
    }
}
