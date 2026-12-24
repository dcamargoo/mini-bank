package com.github.mini_bank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

public record AccountRequestDTO(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must have at most {max} characters")
        String name,

        @NotBlank(message = "CPF is required")
        @Pattern(regexp = "\\d{11}", message = "CPF must have exactly 11 digits")
        @CPF(message = "Invalid CPF")
        String documentId,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must have between {min} and {max} characters")
        String password

) {
}
