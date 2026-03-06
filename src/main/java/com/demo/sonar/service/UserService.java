package com.demo.sonar.service;

import com.demo.sonar.model.User;
import com.demo.sonar.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service utilisateur - contient des problèmes intentionnels pour la démo SonarQube.
 */
@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    // 🐛 CODE SMELL: injection par champ au lieu du constructeur (Sonar: S3305)
    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public User createUser(User user) {
        // 🔴 SECURITY HOTSPOT: mot de passe non hashé (Sonar: S2245)
        logger.info("Creating user: " + user.getUsername() + " with password: " + user.getPassword());
        return userRepository.save(user);
    }

    public User updateUser(Long id, User updatedUser) {
        // 🐛 BUG: NullPointerException potentiel si user non trouvé (Sonar: S2259)
        User user = userRepository.findById(id).get();
        user.setUsername(updatedUser.getUsername());
        user.setEmail(updatedUser.getEmail());
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    // 🐛 CODE SMELL: méthode trop complexe, trop longue (Sonar: S3776)
    public String validateAndProcessUser(User user) {
        String result = "";

        if (user == null) {
            result = "null";
        } else {
            if (user.getUsername() != null) {
                if (user.getUsername().length() > 0) {
                    if (user.getUsername().length() < 3) {
                        result = "username_too_short";
                    } else if (user.getUsername().length() > 50) {
                        result = "username_too_long";
                    } else {
                        if (user.getEmail() != null) {
                            if (user.getEmail().contains("@")) {
                                if (user.getPassword() != null) {
                                    if (user.getPassword().length() >= 8) {
                                        result = "valid";
                                    } else {
                                        result = "password_too_short";
                                    }
                                } else {
                                    result = "password_null";
                                }
                            } else {
                                result = "invalid_email";
                            }
                        } else {
                            result = "email_null";
                        }
                    }
                } else {
                    result = "username_empty";
                }
            } else {
                result = "username_null";
            }
        }
        return result;
    }

    // 🐛 CODE SMELL: duplication de code (Sonar: S1192, S4144)
    public boolean isValidUsername(String username) {
        if (username == null) return false;
        if (username.length() == 0) return false;
        if (username.length() < 3) return false;
        if (username.length() > 50) return false;
        return true;
    }

    public boolean isValidEmail(String email) {
        if (email == null) return false;
        if (email.length() == 0) return false;
        if (!email.contains("@")) return false;
        if (!email.contains(".")) return false;
        return true;
    }

    // 🐛 BUG: comparaison de String avec == (Sonar: S4973)
    public boolean hasAdminRole(User user) {
        return user.getRole() == "ADMIN";
    }

    // 🐛 CODE SMELL: exception swallowed (Sonar: S2221)
    public User findUserSafely(Long id) {
        try {
            return userRepository.findById(id).orElseThrow();
        } catch (Exception e) {
            // exception silencieusement ignorée
            return null;
        }
    }

    // 🐛 CODE SMELL: retourne null au lieu d'Optional (Sonar: S2789)
    public User findByUsername(String username) {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent()) {
            return user.get();
        }
        return null;
    }
}
