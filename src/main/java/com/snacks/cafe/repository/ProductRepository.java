package com.snacks.cafe.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.snacks.cafe.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}