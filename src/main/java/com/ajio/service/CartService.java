package com.ajio.service;


import com.ajio.dto.AddToCartRequestDTO;
import com.ajio.dto.CartResponseDTO;
import com.ajio.dto.UpdateCartItemRequestDTO;

public interface CartService {

    CartResponseDTO addToCart(AddToCartRequestDTO request);

    CartResponseDTO viewCart();

    CartResponseDTO updateQuantity(UpdateCartItemRequestDTO request);

    void removeItem(Long productId);

    void clearCart();
}