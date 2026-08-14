package com.ajio;

import com.ajio.dto.AddToCartRequestDTO;
import com.ajio.entity.Cart;
import com.ajio.entity.CartItem;
import com.ajio.entity.Product;
import com.ajio.entity.User;
import com.ajio.respository.CartItemRepository;
import com.ajio.respository.CartRepository;
import com.ajio.respository.ProductRepository;
import com.ajio.service.impl.CartServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Test
    void shouldThrowExceptionWhenStockIsInsufficient() {

        // Arrange
        User user = new User();
        user.setId(1L);

        Cart cart = new Cart();
        cart.setUser(user);

        Product product = new Product();
        product.setId(1L);
        product.setStock(5);

        AddToCartRequestDTO request = new AddToCartRequestDTO();
        request.setProductId(1L);
        request.setQuantity(10);

        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        // Act + Assert
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> cartService.addToCart(request)
                );

        assertEquals("Insufficient stock", exception.getMessage());

        // Verify
        verify(productRepository).findById(1L);

        verify(cartItemRepository, never())
                .save(any(CartItem.class));
    }
}
