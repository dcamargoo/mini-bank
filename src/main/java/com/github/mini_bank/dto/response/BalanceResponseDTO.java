package com.github.mini_bank.dto.response;

import com.github.mini_bank.entity.Account;

import java.math.BigDecimal;

public record BalanceResponseDTO(
        String accountNumber,
        BigDecimal balance
) {

    public static BalanceResponseDTO from(Account account) {
        return new BalanceResponseDTO(
                account.getAccountNumber(),
                account.getBalance()
        );
    }
}
