package com.ajio.respository;


import com.ajio.entity.Cart;
import com.ajio.entity.CartItem;
import com.ajio.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

}
