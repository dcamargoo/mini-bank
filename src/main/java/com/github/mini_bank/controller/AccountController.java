package com.github.mini_bank.controller;

import com.github.mini_bank.dto.request.AccountRequestDTO;
import com.github.mini_bank.dto.request.ChangePasswordRequestDTO;
import com.github.mini_bank.dto.response.AccountResponseDTO;
import com.github.mini_bank.dto.response.BalanceResponseDTO;
import com.github.mini_bank.dto.response.TransferResponseDTO;
import com.github.mini_bank.enums.TransferType;
import com.github.mini_bank.service.AccountService;
import com.github.mini_bank.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/accounts")
public class AccountController {

    private final AccountService accountService;
    private final TransferService transferService;

    public AccountController(AccountService accountService, TransferService transferService) {
        this.accountService = accountService;
        this.transferService = transferService;
    }

    // (TODO: virar /me com o token)
    @GetMapping("/{id}/transfers")
    public ResponseEntity<PagedModel<TransferResponseDTO>> listTransfers(@PathVariable Long id,
                                                                         @RequestParam(required = false) TransferType type,
                                                                         Pageable pageable) {
        Page<TransferResponseDTO> page = transferService.list(id, type, pageable);
        return ResponseEntity.ok(new PagedModel<>(page));
    }

    @PostMapping
    public ResponseEntity<AccountResponseDTO> create(@RequestBody @Valid AccountRequestDTO request) {
        AccountResponseDTO response = accountService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDTO> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccount(id));
    }

    // (TODO: virar /me com o token)
    @GetMapping("/{id}/balance")
    public ResponseEntity<BalanceResponseDTO> getBalance(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getBalance(id));
    }

    // (TODO: virar /me com o token)
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(@PathVariable Long id,
                                               @RequestBody @Valid ChangePasswordRequestDTO request) {
        accountService.changePassword(id, request);
        return ResponseEntity.noContent().build();
    }
}
