package com.ecommerce.loyalty.repository;

import com.ecommerce.loyalty.model.PointTransaction;
import com.ecommerce.loyalty.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface PointTransactionRepository extends JpaRepository<PointTransaction, UUID> {
    Page<PointTransaction> findByUserOrderByTimestampDesc(User user, Pageable pageable);
    
    Page<PointTransaction> findByUserAndTypeOrderByTimestampDesc(User user, PointTransaction.TransactionType type, Pageable pageable);
    
    Page<PointTransaction> findByUserAndTimestampBetweenOrderByTimestampDesc(
            User user, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    @Query("SELECT pt FROM PointTransaction pt WHERE pt.user = :user AND pt.type = 'EARNED' " +
           "AND pt.expirationDate IS NOT NULL AND pt.expirationDate < :now")
    List<PointTransaction> findExpiredPoints(User user, LocalDateTime now);
}