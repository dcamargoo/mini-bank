package com.github.mini_bank.repository;

import com.github.mini_bank.entity.Transfer;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    Optional<Transfer> findByOriginIdAndIdempotencyKey(Long originId, String idempotencyKey);
    Page<Transfer> findByOriginId(Long originId, Pageable pageable);
    Page<Transfer> findByRecipientId(Long recipientId, Pageable pageable);
    Page<Transfer> findByOriginIdOrRecipientId(Long originId, Long recipientId, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM Transfer t
            WHERE t.origin.id = :originId
              AND t.transferDate >= :since
            """)
    BigDecimal sumSentSince(Long originId, LocalDateTime since);
}
