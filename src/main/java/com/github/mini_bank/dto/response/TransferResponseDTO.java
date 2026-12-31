package com.github.mini_bank.dto.response;

import com.github.mini_bank.entity.Transfer;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponseDTO(
        Long id,
        String originAccountNumber,
        String recipientAccountNumber,
        BigDecimal amount,
        LocalDateTime transferDate
) {

    public static TransferResponseDTO from(Transfer transfer) {
        return new TransferResponseDTO(
                transfer.getId(),
                transfer.getOrigin().getAccountNumber(),
                transfer.getRecipient().getAccountNumber(),
                transfer.getAmount(),
                transfer.getTransferDate()
        );
    }
}
