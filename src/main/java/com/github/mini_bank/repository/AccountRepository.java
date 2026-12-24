package com.github.mini_bank.repository;

import com.github.mini_bank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByDocumentId(String documentId);
    boolean existsByAccountNumber(String accountNumber);
}
