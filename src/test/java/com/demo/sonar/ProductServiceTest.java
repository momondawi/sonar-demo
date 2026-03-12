package com.demo.sonar;

import com.demo.sonar.model.Product;
import com.demo.sonar.repository.ProductRepository;
import com.demo.sonar.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product("Laptop", new BigDecimal("999.99"), 10);
        testProduct.setId(1L);
        testProduct.category = "Electronics";
    }

    @Test
    void getAllProducts_shouldReturnAll() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(testProduct));
        List<Product> result = productService.getAllProducts();
        assertThat(result).hasSize(1);
    }

    @Test
    void getProductById_whenExists_shouldReturn() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        Product result = productService.getProductById(1L);
        assertThat(result.getName()).isEqualTo("Laptop");
    }

    @Test
    void getProductById_whenNotExists_shouldThrow() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createProduct_shouldSave() {
        when(productRepository.save(any())).thenReturn(testProduct);
        Product result = productService.createProduct(testProduct);
        assertThat(result).isNotNull();
        verify(productRepository, times(1)).save(testProduct);
    }

    @Test
    void getProductSummary_shouldReturnString() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(testProduct));
        String summary = productService.getProductSummary();
        assertThat(summary).contains("Laptop");
        assertThat(summary).contains("999.99");
    }

    @Test
    void getProductSummary_whenEmpty_shouldReturnEmptyString() {
        when(productRepository.findAll()).thenReturn(Collections.emptyList());
        String summary = productService.getProductSummary();
        assertThat(summary).isEmpty();
    }

    @Test
    void getAveragePrice_shouldReturnAverage() {
        Product p2 = new Product("Mouse", new BigDecimal("49.99"), 5);
        when(productRepository.findAll()).thenReturn(Arrays.asList(testProduct, p2));
        BigDecimal avg = productService.getAveragePrice();
        assertThat(avg).isEqualByComparingTo(new BigDecimal("524.99"));
    }

    @Test
    void getAveragePrice_whenEmpty_shouldReturnZero() {
        when(productRepository.findAll()).thenReturn(Collections.emptyList());
        BigDecimal avg = productService.getAveragePrice();
        assertThat(avg).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void getAffordableProducts_shouldCallRepository() {
        when(productRepository.findByPriceLessThanEqual(any())).thenReturn(Arrays.asList(testProduct));
        List<Product> result = productService.getAffordableProducts();
        assertThat(result).hasSize(1);
    }

    @Test
    void searchProducts_shouldCallRepository() {
        when(productRepository.findByNameContainingIgnoreCase("Lap")).thenReturn(Arrays.asList(testProduct));
        List<Product> result = productService.searchProducts("Lap");
        assertThat(result).hasSize(1);
    }

    @Test
    void processProductExport_shouldNotThrow() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(testProduct));
        productService.processProductExport();
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void deleteProduct_shouldCallRepository() {
        doNothing().when(productRepository).deleteById(1L);
        productService.deleteProduct(1L);
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void updateProduct_shouldUpdateFields() {
        Product updated = new Product("Updated Laptop", new BigDecimal("799.99"), 5);
        updated.setDescription("Updated description");
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any())).thenReturn(testProduct);
        Product result = productService.updateProduct(1L, updated);
        assertThat(result).isNotNull();
        verify(productRepository).save(any());
    }

    @Test
    void updateProduct_whenNotFound_shouldThrow() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        Product updated = new Product("X", new BigDecimal("1.00"), 1);
        assertThatThrownBy(() -> productService.updateProduct(99L, updated))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
