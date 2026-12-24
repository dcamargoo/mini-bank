package com.github.mini_bank.dto.response;

import com.github.mini_bank.entity.Account;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponseDTO(
        String accountNumber,
        String name,
        BigDecimal balance,
        LocalDateTime signupDate
) {

    public static AccountResponseDTO from(Account account) {
        return new AccountResponseDTO(
                account.getAccountNumber(),
                account.getName(),
                account.getBalance(),
                account.getSignupDate()
        );
    }
}