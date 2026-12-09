package com.snacks.cafe.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.snacks.cafe.entity.Product;
import com.snacks.cafe.service.ProductService;

@RestController
@RequestMapping("/api")
public class MenuController {

    @Autowired
    private ProductService productService;

    @GetMapping("/menu")
    public List<Product> menu() {
        return productService.getAll();
    }
}