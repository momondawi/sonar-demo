package com.demo.sonar.service;

import com.demo.sonar.model.Product;
import com.demo.sonar.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        // 🐛 BUG: NoSuchElementException non gérée (Sonar: S2259)
        return productRepository.findById(id).get();
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    // 🐛 CODE SMELL: concaténation de String dans une boucle (Sonar: S1643)
    public String getProductSummary() {
        List<Product> products = productRepository.findAll();
        String summary = "";
        for (Product p : products) {
            summary += p.getName() + " (" + p.getPrice() + "), ";
        }
        return summary;
    }

    // 🐛 BUG: division par zéro possible (Sonar: S3518)
    public BigDecimal getAveragePrice() {
        List<Product> products = productRepository.findAll();
        BigDecimal total = BigDecimal.ZERO;
        for (Product p : products) {
            total = total.add(p.getPrice());
        }
        // Pas de vérification si products.size() == 0
        return total.divide(BigDecimal.valueOf(products.size()));
    }

    // 🐛 CODE SMELL: magic numbers (Sonar: S109)
    public List<Product> getAffordableProducts() {
        return productRepository.findByPriceLessThanEqual(new BigDecimal("99.99"));
    }

    // 🐛 CODE SMELL: List initialisée mais jamais utilisée (Sonar: S1854)
    public List<Product> searchProducts(String query) {
        List<Product> results = new ArrayList<>();
        results = productRepository.findByNameContainingIgnoreCase(query);
        return results;
    }

    // 🐛 BUG: ressource non fermée (ici simulée) - (Sonar: S2093)
    public void processProductExport() {
        StringBuilder sb = new StringBuilder();
        List<Product> products = productRepository.findAll();
        for (Product p : products) {
            sb.append(p.getName()).append(";").append(p.getPrice()).append("\n");
        }
        // Simulation : dans un vrai cas, un FileWriter non fermé serait détecté
        System.out.println(sb.toString()); // 🐛 CODE SMELL: System.out (Sonar: S106)
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product product = productRepository.findById(id).get();
        product.setName(updatedProduct.getName());
        product.setDescription(updatedProduct.getDescription());
        product.setPrice(updatedProduct.getPrice());
        product.setStock(updatedProduct.getStock());
        return productRepository.save(product);
    }
}
