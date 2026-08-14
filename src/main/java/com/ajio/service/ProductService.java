package com.ajio.service;



import com.ajio.dto.PageResponse;
import com.ajio.dto.ProductRequestDTO;
import com.ajio.dto.ProductResponseDTO;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    ProductResponseDTO createProduct(ProductRequestDTO request);

    ProductResponseDTO getProductById(Long id);

    PageResponse<ProductResponseDTO> getAllProducts(int page, int size, String sortBy, String direction, String keyword, String category, BigDecimal minPrice, BigDecimal maxPrice);

    ProductResponseDTO updateProduct(Long id, ProductRequestDTO request);

    void deleteProduct(Long id);
}