package com.projeto.backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.projeto.backend.dto.BankAccountCreateRequest;
import com.projeto.backend.dto.BankAccountResponse;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.BankAccountRepository;
import com.projeto.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BankAccountServiceImplTest {

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private User user;

    @Mock
    private BankAccount bankAccount;

    @InjectMocks
    private BankAccountServiceImpl bankAccountService;

    @Test
    void shouldCreateBankAccountForUser() {
        UUID userId = UUID.randomUUID();
        BankAccountCreateRequest request = request();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);
        when(bankAccountRepository.save(any(BankAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BankAccountResponse response = bankAccountService.createBankAccount(userId, request);

        assertEquals(request.name(), response.name());
        assertEquals(request.financialInstitution(), response.financialInstitution());
        assertEquals(request.initialBalance(), response.initialBalance());
        assertEquals(request.initialBalance(), response.currentBalance());
        assertEquals(request.context(), response.context());
        assertEquals(userId, response.userId());
        assertNotNull(response.initialBalanceUpdatedAt());
        verify(bankAccountRepository).save(any(BankAccount.class));
    }

    @Test
    void shouldNotCreateBankAccountForMissingUser() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> bankAccountService.createBankAccount(userId, request()));
    }

    @Test
    void shouldUpdateOnlyBankAccountOwnedByUser() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        BankAccountCreateRequest request = request();
        when(bankAccountRepository.findByIdAndUser_Id(bankAccountId, userId))
                .thenReturn(Optional.of(bankAccount));
        when(bankAccountRepository.save(bankAccount)).thenReturn(bankAccount);
        when(bankAccount.getUser()).thenReturn(user);
        when(bankAccount.getInitialBalance()).thenReturn(50.0);
        when(user.getId()).thenReturn(userId);

        BankAccountResponse response = bankAccountService.updateBankAccount(userId, bankAccountId, request);

        verify(bankAccountRepository).findByIdAndUser_Id(bankAccountId, userId);
        verify(bankAccount).setName(request.name());
        verify(bankAccount).setFinancialInstitution(request.financialInstitution());
        verify(bankAccount).setInitialBalance(request.initialBalance());
        verify(bankAccount).setCurrentBalance(request.initialBalance());
        verify(bankAccount).setContext(request.context());
        assertEquals(userId, response.userId());
    }

    @Test
    void shouldPreserveInitialBalanceTimestampWhenInitialBalanceDoesNotChange() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        BankAccountCreateRequest request = request();
        when(bankAccountRepository.findByIdAndUser_Id(bankAccountId, userId))
                .thenReturn(Optional.of(bankAccount));
        when(bankAccountRepository.save(bankAccount)).thenReturn(bankAccount);
        when(bankAccount.getInitialBalance()).thenReturn(request.initialBalance());
        when(bankAccount.getUser()).thenReturn(user);
        when(user.getId()).thenReturn(userId);

        bankAccountService.updateBankAccount(userId, bankAccountId, request);

        verify(bankAccount, org.mockito.Mockito.never()).setInitialBalance(request.initialBalance());
        verify(bankAccount, org.mockito.Mockito.never()).setCurrentBalance(request.initialBalance());
    }

    @Test
    void shouldNotUpdateBankAccountOwnedByAnotherUser() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        when(bankAccountRepository.findByIdAndUser_Id(bankAccountId, userId)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> bankAccountService.updateBankAccount(userId, bankAccountId, request()));
    }

    @Test
    void shouldListBankAccountsForExistingUser() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(true);
        when(bankAccountRepository.findAllByUser_Id(userId)).thenReturn(List.of(bankAccount));
        when(bankAccount.getUser()).thenReturn(user);
        when(user.getId()).thenReturn(userId);

        List<BankAccountResponse> responses = bankAccountService.getBankAccounts(userId);

        assertEquals(1, responses.size());
        assertEquals(userId, responses.get(0).userId());
    }

    @Test
    void shouldRejectListingAccountsForMissingUser() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> bankAccountService.getBankAccounts(userId));
    }

    @Test
    void shouldFindBankAccountOwnedByUser() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        when(bankAccountRepository.findByIdAndUser_Id(bankAccountId, userId))
                .thenReturn(Optional.of(bankAccount));
        when(bankAccount.getUser()).thenReturn(user);
        when(user.getId()).thenReturn(userId);

        BankAccountResponse response = bankAccountService.getBankAccount(userId, bankAccountId);

        assertNotNull(response);
        assertEquals(userId, response.userId());
    }

    @Test
    void shouldNotFindBankAccountOwnedByAnotherUser() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        when(bankAccountRepository.findByIdAndUser_Id(bankAccountId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> bankAccountService.getBankAccount(userId, bankAccountId));
    }

    @Test
    void shouldDeleteBankAccountOwnedByUser() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        when(bankAccountRepository.findByIdAndUser_Id(bankAccountId, userId))
                .thenReturn(Optional.of(bankAccount));

        bankAccountService.deleteBankAccount(userId, bankAccountId);

        verify(bankAccountRepository).delete(bankAccount);
    }

    @Test
    void shouldNotDeleteBankAccountOwnedByAnotherUser() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        when(bankAccountRepository.findByIdAndUser_Id(bankAccountId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> bankAccountService.deleteBankAccount(userId, bankAccountId));
    }

    private BankAccountCreateRequest request() {
        return new BankAccountCreateRequest(
                "Conta principal",
                "Banco",
                100.0,
                Context.PESSOAL);
    }
}
