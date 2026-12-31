package com.github.mini_bank.repository;

import com.github.mini_bank.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    Optional<Transfer> findByOriginIdAndIdempotencyKey(Long originId, String idempotencyKey);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM Transfer t
            WHERE t.origin.id = :originId
              AND t.transferDate >= :since
            """)
    BigDecimal sumSentSince(Long originId, LocalDateTime since);
}
