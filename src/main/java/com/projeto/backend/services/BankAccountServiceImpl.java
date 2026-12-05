package com.projeto.backend.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.projeto.backend.dto.BankAccountCreateRequest;
import com.projeto.backend.dto.BankAccountResponse;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.BankAccountRepository;
import com.projeto.backend.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;

@Service 
public class BankAccountServiceImpl implements BankAccountService {
    private final BankAccountRepository bankAccountRepository;
    private final UserRepository userRepository;

    public BankAccountServiceImpl(BankAccountRepository bankAccountRepository, UserRepository userRepository) {
        this.bankAccountRepository = bankAccountRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public BankAccountResponse createBankAccount(UUID userId, BankAccountCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        BankAccount bankAccount = new BankAccount(
                request.name(),
                request.financialInstitution(),
                request.initialBalance(),
                request.context(),
                user);

        BankAccount saved = bankAccountRepository.save(bankAccount);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public BankAccountResponse updateBankAccount(UUID userId, UUID bankAccountId, BankAccountCreateRequest request) {
        BankAccount bankAccount = bankAccountRepository
                .findWithLockByIdInAndUser_IdOrderById(Set.of(bankAccountId), userId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bank account not found for user: " + bankAccountId));

        bankAccount.setName(request.name());
        bankAccount.setFinancialInstitution(request.financialInstitution());
        BigDecimal currentInitialBalance = bankAccount.getInitialBalance();
        if (currentInitialBalance == null
                || currentInitialBalance.compareTo(request.initialBalance()) != 0) {
            BigDecimal previousBalance = Objects.requireNonNullElse(
                    bankAccount.getInitialBalance(), BigDecimal.ZERO);
            BigDecimal difference = request.initialBalance().subtract(previousBalance);
            bankAccount.setInitialBalance(request.initialBalance());
            bankAccount.setCurrentBalance(bankAccount.getCurrentBalance().add(difference));
        }
        bankAccount.setContext(request.context());

        BankAccount updated = bankAccountRepository.save(bankAccount);
        return toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankAccountResponse> getBankAccounts(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found: " + userId);
        }

        return bankAccountRepository.findAllByUser_Id(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountResponse getBankAccount(UUID userId, UUID bankAccountId) {
        BankAccount bankAccount = bankAccountRepository.findByIdAndUser_Id(bankAccountId, userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bank account not found for user: " + bankAccountId));
        return toResponse(bankAccount);
    }

    @Override
    @Transactional
    public void deleteBankAccount(UUID userId, UUID bankAccountId) {
        BankAccount bankAccount = bankAccountRepository.findByIdAndUser_Id(bankAccountId, userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bank account not found for user: " + bankAccountId));
        bankAccountRepository.delete(bankAccount);
    }

    private BankAccountResponse toResponse(BankAccount saved) {
        return new BankAccountResponse(
                saved.getId(),
                saved.getName(),
                saved.getFinancialInstitution(),
                saved.getInitialBalance(),
                saved.getCurrentBalance(),
                saved.getInitialBalanceUpdatedAt(),
                saved.getContext(),
                saved.getUser().getId());
    }
}
