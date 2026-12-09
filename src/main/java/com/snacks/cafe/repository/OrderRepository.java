package com.snacks.cafe.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.snacks.cafe.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByOrderTimeDesc(Long userId);
}