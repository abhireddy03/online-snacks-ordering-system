package com.snacks.cafe.controller;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.snacks.cafe.entity.Order;
import com.snacks.cafe.entity.User;
import com.snacks.cafe.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/place")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> place(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body("Please login first");
        }
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            return ResponseEntity.badRequest().body("Cart is empty");
        }
        Order order = orderService.placeOrder(user, cart);
        session.removeAttribute("cart");
        return ResponseEntity.ok(Map.of("orderId", order.getId(), "total", order.getTotal()));
    }
}