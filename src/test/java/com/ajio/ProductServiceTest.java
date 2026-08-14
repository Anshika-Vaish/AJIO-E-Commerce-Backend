package com.ajio;

import com.ajio.dto.ProductRequestDTO;
import com.ajio.dto.ProductResponseDTO;
import com.ajio.entity.Product;
import com.ajio.exceptions.ResourceNotFoundException;
import com.ajio.respository.ProductRepository;
import com.ajio.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void shouldCreateProductSuccessfully() {

        // Arrange

        ProductRequestDTO request = new ProductRequestDTO();

        request.setName("Nike Shoes");
        request.setDescription("Running shoes");
        request.setPrice(BigDecimal.valueOf(2999));
        request.setStock(10);
        request.setCategory("Footwear");


        Product savedProduct = new Product();

        savedProduct.setId(1L);
        savedProduct.setName("Nike Shoes");
        savedProduct.setDescription("Running shoes");
        savedProduct.setPrice(BigDecimal.valueOf(2999));
        savedProduct.setStock(10);
        savedProduct.setCategory("Footwear");


        when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);


        // Act

        ProductResponseDTO response =
                productService.createProduct(request);


        // Assert

        assertNotNull(response);

        assertEquals(1L, response.getId());
        assertEquals("Nike Shoes", response.getName());
        assertEquals("Running shoes", response.getDescription());
        assertEquals(BigDecimal.valueOf(2999), response.getPrice());
        assertEquals(10, response.getStock());
        assertEquals("Footwear", response.getCategory());


        // Verify

        verify(productRepository)
                .save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        // Arrange
        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(999L)
        );

        // Verify
        verify(productRepository).findById(999L);
    }

    @Test
    void shouldReturnProductWhenProductExists() {

        // Arrange
        Product product = new Product();

        product.setId(1L);
        product.setName("Nike Shoes");
        product.setDescription("Running shoes");
        product.setPrice(BigDecimal.valueOf(2999));
        product.setStock(10);
        product.setCategory("Footwear");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));


        // Act
        ProductResponseDTO response =
                productService.getProductById(1L);


        // Assert
        assertNotNull(response);

        assertEquals(1L, response.getId());
        assertEquals("Nike Shoes", response.getName());
        assertEquals("Running shoes", response.getDescription());
        assertEquals(BigDecimal.valueOf(2999), response.getPrice());
        assertEquals(10, response.getStock());
        assertEquals("Footwear", response.getCategory());


        // Verify
        verify(productRepository).findById(1L);
    }

}