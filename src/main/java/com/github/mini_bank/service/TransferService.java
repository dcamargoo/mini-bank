package com.github.mini_bank.service;

import com.github.mini_bank.dto.request.TransferRequestDTO;
import com.github.mini_bank.dto.response.TransferResponseDTO;
import com.github.mini_bank.dto.response.TransferResult;
import com.github.mini_bank.entity.Account;
import com.github.mini_bank.entity.Transfer;
import com.github.mini_bank.enums.TransferType;
import com.github.mini_bank.exception.BusinessRuleException;
import com.github.mini_bank.exception.ResourceNotFoundException;
import com.github.mini_bank.repository.AccountRepository;
import com.github.mini_bank.repository.TransferRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class TransferService {

    private static final BigDecimal DAILY_LIMIT = new BigDecimal("5000.00");

    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;

    public TransferService(TransferRepository transferRepository, AccountRepository accountRepository) {
        this.transferRepository = transferRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public TransferResult create(Long originId, String idempotencyKey, TransferRequestDTO request) {

        Account originAccount = accountRepository.findByIdForUpdate(originId)
                .orElseThrow(() -> new ResourceNotFoundException("Account id %d does not exist".formatted(originId)));

        Optional<Transfer> existingTransfer = transferRepository.findByOriginIdAndIdempotencyKey(originId, idempotencyKey);
        if (existingTransfer.isPresent()) {
            return new TransferResult(TransferResponseDTO.from(existingTransfer.get()), false);
        }

        Account recipientAccount = accountRepository.findByAccountNumber(request.recipientAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Account number %s does not exist".formatted(request.recipientAccountNumber())));

        if (originAccount.getId().equals(recipientAccount.getId())) {
            throw new BusinessRuleException("A transfer must occur between two different accounts");
        }

        if (originAccount.getBalance().compareTo(request.amount()) < 0) {
            throw new BusinessRuleException("Not enough balance in origin account to complete the transfer");
        }

        BigDecimal sentToday = transferRepository.sumSentSince(originId, LocalDate.now().atStartOfDay());
        if (sentToday.add(request.amount()).compareTo(DAILY_LIMIT) > 0) {
            throw new BusinessRuleException("Daily transfer limit of %s exceeded".formatted(DAILY_LIMIT));
        }

        originAccount.setBalance(originAccount.getBalance().subtract(request.amount()));
        recipientAccount.setBalance(recipientAccount.getBalance().add(request.amount()));

        Transfer transfer = new Transfer();
        transfer.setAmount(request.amount());
        transfer.setOrigin(originAccount);
        transfer.setRecipient(recipientAccount);
        transfer.setIdempotencyKey(idempotencyKey);

        Transfer savedTransfer = transferRepository.save(transfer);

        return new TransferResult(TransferResponseDTO.from(savedTransfer), true);
    }

    @Transactional(readOnly = true)
    public Page<TransferResponseDTO> list(Long accountId, TransferType type, Pageable pageable) {
        if (!accountRepository.existsById(accountId)) {
            throw new ResourceNotFoundException("Account %d is not registered".formatted(accountId));
        }

        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by("transferDate").descending());

        Page<Transfer> transfers;
        if (type == null) {
            transfers = transferRepository.findByOriginIdOrRecipientId(accountId, accountId, sorted);
        } else if (type == TransferType.SENT) {
            transfers = transferRepository.findByOriginId(accountId, sorted);
        } else {
            transfers = transferRepository.findByRecipientId(accountId, sorted);
        }

        return transfers.map(TransferResponseDTO::from);
    }

}
