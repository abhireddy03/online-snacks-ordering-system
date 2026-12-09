package com.snacks.cafe.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.snacks.cafe.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}