package com.snacks.cafe.controller;

import jakarta.servlet.http.HttpSession;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.snacks.cafe.entity.Product;
import com.snacks.cafe.service.ProductService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private ProductService productService;

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getCart(HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @PostMapping("/add/{productId}")
    public ResponseEntity<String> add(@PathVariable Long productId, HttpSession session) {
        if (productService.getById(productId) == null) {
            return ResponseEntity.badRequest().body("No such product");
        }
        getCart(session).merge(productId, 1, Integer::sum);
        return ResponseEntity.ok("Added");
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<String> remove(@PathVariable Long productId, HttpSession session) {
        getCart(session).remove(productId);
        return ResponseEntity.ok("Removed");
    }

    @GetMapping
    public Map<String, Object> view(HttpSession session) {
        Map<Long, Integer> cart = getCart(session);
        java.util.List<Map<String, Object>> lines = new java.util.ArrayList<>();
        double total = 0;
        for (Map.Entry<Long, Integer> e : cart.entrySet()) {
            Product p = productService.getById(e.getKey());
            if (p == null) continue;
            Map<String, Object> line = new LinkedHashMap<>();
            line.put("id", p.getId());
            line.put("name", p.getName());
            line.put("price", p.getPrice());
            line.put("quantity", e.getValue());
            lines.add(line);
            total += p.getPrice() * e.getValue();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", lines);
        result.put("total", total);
        return result;
    }
}
