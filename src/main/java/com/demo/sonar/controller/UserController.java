package com.demo.sonar.controller;

import com.demo.sonar.model.User;
import com.demo.sonar.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller pour les utilisateurs.
 * Contient des problèmes de sécurité intentionnels pour la démo SonarQube.
 */
@RestController
@RequestMapping("/api/users")
// 🔴 SECURITY HOTSPOT: CORS trop permissif (Sonar: S5122)
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                // 🐛 CODE SMELL: retourne 404 sans corps explicatif
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    // 🐛 CODE SMELL: pas de validation @Valid (Sonar: S5146)
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User created = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            User updated = userService.updateUser(id, user);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            // 🐛 CODE SMELL: exception capturée et ignorée (Sonar: S2221)
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // 🔴 VULNERABILITY: paramètre directement utilisé dans la réponse (XSS) (Sonar: S5131)
    @GetMapping("/search")
    public ResponseEntity<String> searchUser(@RequestParam String username) {
        User user = userService.findByUsername(username);
        if (user == null) {
            return ResponseEntity.ok("Utilisateur non trouvé: " + username);
        }
        return ResponseEntity.ok("Trouvé: " + user.getUsername());
    }

    // 🐛 CODE SMELL: endpoint dupliqué avec logique identique (Sonar: S4144)
    @GetMapping("/find")
    public ResponseEntity<String> findUser(@RequestParam String username) {
        User user = userService.findByUsername(username);
        if (user == null) {
            return ResponseEntity.ok("Utilisateur non trouvé: " + username);
        }
        return ResponseEntity.ok("Trouvé: " + user.getUsername());
    }

    // 🔴 SECURITY HOTSPOT: exposition d'informations sensibles (Sonar: S6290)
    @GetMapping("/admin/dump")
    public List<User> dumpAllUsers() {
        return userService.getAllUsers();
    }
}
