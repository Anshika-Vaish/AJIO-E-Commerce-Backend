package com.ajio.controller;

import com.ajio.dto.AddToCartRequestDTO;
import com.ajio.dto.CartResponseDTO;
import com.ajio.dto.UpdateCartItemRequestDTO;
import com.ajio.service.CartService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Cart", description = "Shopping Cart APIs")
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<CartResponseDTO> addToCart(
            @Valid @RequestBody AddToCartRequestDTO request) {

        return new ResponseEntity<>(
                cartService.addToCart(request),
                HttpStatus.CREATED
        );
    }

    @GetMapping
    public ResponseEntity<CartResponseDTO> viewCart() {

        return ResponseEntity.ok(cartService.viewCart());
    }

    @PutMapping("/update")
    public ResponseEntity<CartResponseDTO> updateQuantity(
            @Valid @RequestBody UpdateCartItemRequestDTO request) {

        return ResponseEntity.ok(
                cartService.updateQuantity(request)
        );
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<String> removeItem(
            @PathVariable Long productId) {

        cartService.removeItem(productId);

        return ResponseEntity.ok("Item removed successfully");
    }

    @DeleteMapping("/clear")
    public ResponseEntity<String> clearCart() {

        cartService.clearCart();

        return ResponseEntity.ok("Cart cleared successfully");
    }
}