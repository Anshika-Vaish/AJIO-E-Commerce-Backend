package com.ajio;

import com.ajio.controller.ProductController;
import com.ajio.dto.ProductRequestDTO;
import com.ajio.dto.ProductResponseDTO;
import com.ajio.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Test
    void shouldCreateProduct() throws Exception {

        ProductResponseDTO response = new ProductResponseDTO();

        response.setId(1L);
        response.setName("Nike Shoes");
        response.setDescription("Running shoes");
        response.setPrice(BigDecimal.valueOf(2999));
        response.setStock(10);
        response.setCategory("Footwear");

        when(productService.createProduct(any(ProductRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Nike Shoes",
                                    "description": "Running shoes",
                                    "price": 2999,
                                    "stock": 10,
                                    "category": "Footwear"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Nike Shoes"))
                .andExpect(jsonPath("$.price").value(2999));

        verify(productService) .createProduct(any(ProductRequestDTO.class)); }

    }
}