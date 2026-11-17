package com.projeto.backend.services;

import java.util.List;
import java.util.UUID;

import com.projeto.backend.dto.BankAccountCreateRequest;
import com.projeto.backend.dto.BankAccountResponse;

public interface BankAccountService {
    BankAccountResponse createBankAccount(UUID userId, BankAccountCreateRequest request);

    BankAccountResponse updateBankAccount(UUID userId, UUID bankAccountId, BankAccountCreateRequest request);

    List<BankAccountResponse> getBankAccounts(UUID userId);

    BankAccountResponse getBankAccount(UUID userId, UUID bankAccountId);

    void deleteBankAccount(UUID userId, UUID bankAccountId);
}
