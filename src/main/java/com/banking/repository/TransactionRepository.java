package com.banking.repository;

import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Data access operations for bank transaction records.
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t JOIN FETCH t.bankAccount a WHERE a.user = :user ORDER BY t.createdAt DESC, t.id DESC")
    List<Transaction> findRecentByUser(@Param("user") User user, Pageable pageable);

    @Query("""
            SELECT t FROM Transaction t
            JOIN FETCH t.bankAccount a
            WHERE a.user = :user
              AND (:accountId IS NULL OR a.id = :accountId)
              AND (:type IS NULL OR t.transactionType = :type)
            ORDER BY t.createdAt DESC, t.id DESC
            """)
    List<Transaction> findFilteredByUser(
            @Param("user") User user,
            @Param("accountId") Long accountId,
            @Param("type") TransactionType type
    );

    boolean existsByReferenceNumber(String referenceNumber);
}
