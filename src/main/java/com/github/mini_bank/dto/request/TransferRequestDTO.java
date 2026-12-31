package com.github.mini_bank.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransferRequestDTO(

        @NotBlank(message = "Recipient account number is required")
        @Pattern(regexp = "\\d{8}", message = "Recipient account number must have exactly 8 digits")
        String recipientAccountNumber,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "Amount must have at most 2 decimal places")
        BigDecimal amount

) {
}