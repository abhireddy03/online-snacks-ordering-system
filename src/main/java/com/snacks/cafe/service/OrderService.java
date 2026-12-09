package com.snacks.cafe.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.snacks.cafe.entity.*;
import com.snacks.cafe.repository.*;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    // cart: productId -> quantity
    public Order placeOrder(User user, Map<Long, Integer> cart) {
        Order order = new Order();
        order.setUser(user);
        order.setOrderTime(LocalDateTime.now());

        double total = 0;
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Product product = productRepository.findById(entry.getKey()).orElse(null);
            if (product == null) continue;

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(entry.getValue());
            order.getItems().add(item);

            total += product.getPrice() * entry.getValue();
        }
        order.setTotal(total);
        return orderRepository.save(order);
    }

    public List<Order> history(Long userId) {
        return orderRepository.findByUserIdOrderByOrderTimeDesc(userId);
    }
}