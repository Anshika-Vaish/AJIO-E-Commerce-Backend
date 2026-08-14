package com.ajio.respository;

import com.ajio.entity.Order;
import com.ajio.entity.User;
import com.ajio.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser(User user);

    Optional<Order> findByIdAndUser(Long id, User user);

    List<Order> findByStatus(OrderStatus status);
}
