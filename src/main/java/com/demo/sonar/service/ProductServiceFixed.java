package com.demo.sonar.service;

import com.demo.sonar.model.Product;
import com.demo.sonar.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * ProductService - VERSION CORRIGÉE (branche fix).
 */
@Service
public class ProductServiceFixed {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceFixed.class);

    // ✅ FIX S109: constante nommée au lieu de magic number
    private static final BigDecimal AFFORDABLE_PRICE_THRESHOLD = new BigDecimal("99.99");

    private final ProductRepository productRepository;

    public ProductServiceFixed(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // ✅ FIX S2259: orElseThrow au lieu de .get()
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    // ✅ FIX S1643: StringBuilder au lieu de concaténation dans une boucle
    public String getProductSummary() {
        List<Product> products = productRepository.findAll();
        StringBuilder summary = new StringBuilder();
        for (Product p : products) {
            summary.append(p.getName())
                   .append(" (")
                   .append(p.getPrice())
                   .append("), ");
        }
        return summary.toString();
    }

    // ✅ FIX S3518: vérification division par zéro
    public BigDecimal getAveragePrice() {
        List<Product> products = productRepository.findAll();
        if (products.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = products.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(products.size()), 2, RoundingMode.HALF_UP);
    }

    // ✅ FIX S109: constante nommée
    public List<Product> getAffordableProducts() {
        return productRepository.findByPriceLessThanEqual(AFFORDABLE_PRICE_THRESHOLD);
    }

    // ✅ FIX S1854: variable inutile supprimée
    public List<Product> searchProducts(String query) {
        return productRepository.findByNameContainingIgnoreCase(query);
    }

    // ✅ FIX S106: System.out remplacé par logger
    public void processProductExport() {
        StringBuilder sb = new StringBuilder();
        List<Product> products = productRepository.findAll();
        for (Product p : products) {
            sb.append(p.getName()).append(";").append(p.getPrice()).append("\n");
        }
        logger.info("Product export:\n{}", sb);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        product.setName(updatedProduct.getName());
        product.setDescription(updatedProduct.getDescription());
        product.setPrice(updatedProduct.getPrice());
        product.setStock(updatedProduct.getStock());
        return productRepository.save(product);
    }
}
