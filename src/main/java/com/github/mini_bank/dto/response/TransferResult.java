package com.github.mini_bank.dto.response;

public record TransferResult(
        TransferResponseDTO transfer,
        boolean created
) {
}
