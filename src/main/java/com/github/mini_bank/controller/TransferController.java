package com.github.mini_bank.controller;

import com.github.mini_bank.dto.request.TransferRequestDTO;
import com.github.mini_bank.dto.response.TransferResponseDTO;
import com.github.mini_bank.dto.response.TransferResult;
import com.github.mini_bank.service.TransferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService){
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponseDTO> create(@RequestHeader("X-Account-Id") Long originId,
                                                      @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey,
                                                      @RequestBody @Valid TransferRequestDTO request) {
        TransferResult result = transferService.create(originId, idempotencyKey, request);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.transfer());
    }
}
