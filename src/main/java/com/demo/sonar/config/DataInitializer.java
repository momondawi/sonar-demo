package com.demo.sonar.config;

import com.demo.sonar.model.Product;
import com.demo.sonar.model.User;
import com.demo.sonar.repository.ProductRepository;
import com.demo.sonar.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository,
                                      ProductRepository productRepository) {
        return args -> {
            // Création d'utilisateurs de démo
            User admin = new User("admin", "admin@demo.com");
            admin.setPassword("admin123"); // mot de passe en clair volontaire pour Sonar
            admin.setRole("ADMIN");
            userRepository.save(admin);

            User john = new User("john.doe", "john@demo.com");
            john.setPassword("password");
            userRepository.save(john);

            User jane = new User("jane.doe", "jane@demo.com");
            jane.setPassword("1234");
            userRepository.save(jane);

            // Création de produits de démo
            Product laptop = new Product("Laptop Dell XPS", new BigDecimal("1299.99"), 10);
            laptop.category = "Electronics";
            laptop.setDescription("Powerful laptop for developers");
            productRepository.save(laptop);

            Product mouse = new Product("Logitech MX Master", new BigDecimal("89.99"), 50);
            mouse.category = "Accessories";
            mouse.setDescription("Ergonomic wireless mouse");
            productRepository.save(mouse);

            Product keyboard = new Product("Mechanical Keyboard", new BigDecimal("149.99"), 25);
            keyboard.category = "Accessories";
            keyboard.setDescription("RGB mechanical keyboard");
            productRepository.save(keyboard);

            Product monitor = new Product("4K Monitor 27\"", new BigDecimal("599.99"), 8);
            monitor.category = "Electronics";
            monitor.setDescription("Ultra HD professional monitor");
            productRepository.save(monitor);

            Product headset = new Product("Noise-Cancelling Headset", new BigDecimal("299.99"), 15);
            headset.category = "Audio";
            headset.setDescription("Premium wireless headset");
            productRepository.save(headset);
        };
    }
}
