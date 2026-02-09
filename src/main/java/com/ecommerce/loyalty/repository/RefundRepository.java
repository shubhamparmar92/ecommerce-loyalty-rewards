package com.ecommerce.loyalty.repository;

import com.ecommerce.loyalty.model.Refund;
import com.ecommerce.loyalty.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RefundRepository extends JpaRepository<Refund, UUID> {
    Page<Refund> findByUserOrderByRequestedAtDesc(User user, Pageable pageable);
}