package com.ecommerce.loyalty.repository;

import com.ecommerce.loyalty.model.Cart;
import com.ecommerce.loyalty.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartRepository extends JpaRepository<Cart, UUID> {
    Optional<Cart> findByUser(User user);
}