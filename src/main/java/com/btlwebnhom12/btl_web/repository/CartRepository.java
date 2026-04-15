package com.btlwebnhom12.btl_web.repository;

import com.btlwebnhom12.btl_web.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Integer> {
    Optional<Cart> findByUser_IdAndStatus(Integer userId, Cart.Status status);
}

