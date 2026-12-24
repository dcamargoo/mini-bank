package com.github.mini_bank.service;

import com.github.mini_bank.dto.request.AccountRequestDTO;
import com.github.mini_bank.dto.request.ChangePasswordRequestDTO;
import com.github.mini_bank.dto.response.AccountResponseDTO;
import com.github.mini_bank.entity.Account;
import com.github.mini_bank.exception.BusinessRuleException;
import com.github.mini_bank.exception.ConflictException;
import com.github.mini_bank.exception.InvalidPasswordException;
import com.github.mini_bank.exception.ResourceNotFoundException;
import com.github.mini_bank.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.security.SecureRandom;

@Service
public class AccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }

    @Transactional
    public AccountResponseDTO create(AccountRequestDTO request){
        if(accountRepository.existsByDocumentId(request.documentId())){
            throw new ConflictException("CPF already registered");
        }

        Account account = new Account();
        account.setName(request.name());
        account.setDocumentId(request.documentId());
        account.setAccountNumber(generateAccountNumber());
        account.setPassword(request.password());

        Account saved = accountRepository.save(account);
        return AccountResponseDTO.from(saved);
    }

    @Transactional(readOnly = true)
    public AccountResponseDTO getAccount(Long id){
        return AccountResponseDTO.from(findAccount(id));
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long id){
        Account account = findAccount(id);
        BigDecimal balance = account.getBalance();
        return balance;
    }

    @Transactional
    public void changePassword(Long id , ChangePasswordRequestDTO request){
        Account account = findAccount(id);

        String currentPassword = account.getPassword();
        String requestCurrentPassword = request.currentPassword();
        String requestNewPassword = request.newPassword();

        if(!currentPassword.equals(requestCurrentPassword)){
            throw new BusinessRuleException("Current password is incorrect");
        }

        if(currentPassword.equals(requestNewPassword)){
            throw new InvalidPasswordException("New password must be different from the current one");
        }

        account.setPassword(requestNewPassword);
        accountRepository.save(account);

    }

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account %d is not registered".formatted(id)));
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = String.valueOf(10_000_000 + RANDOM.nextInt(90_000_000));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

}