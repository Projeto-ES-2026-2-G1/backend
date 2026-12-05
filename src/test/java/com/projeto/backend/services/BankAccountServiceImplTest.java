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
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
        when(bankAccountRepository.findWithLockByIdInAndUser_IdOrderById(Set.of(bankAccountId), userId))
                .thenReturn(List.of(bankAccount));
        when(bankAccountRepository.save(bankAccount)).thenReturn(bankAccount);
        when(bankAccount.getUser()).thenReturn(user);
        when(bankAccount.getInitialBalance()).thenReturn(BigDecimal.valueOf(50.0));
        when(bankAccount.getCurrentBalance()).thenReturn(BigDecimal.valueOf(50.0));
        when(user.getId()).thenReturn(userId);

        BankAccountResponse response = bankAccountService.updateBankAccount(userId, bankAccountId, request);

        verify(bankAccountRepository).findWithLockByIdInAndUser_IdOrderById(Set.of(bankAccountId), userId);
        verify(bankAccount).setName(request.name());
        verify(bankAccount).setFinancialInstitution(request.financialInstitution());
        verify(bankAccount).setInitialBalance(request.initialBalance());
        verify(bankAccount).setCurrentBalance(request.initialBalance());
        verify(bankAccount).setContext(request.context());
        assertEquals(userId, response.userId());
    }

    @Test
    void shouldKeepTransactionsInCurrentBalanceWhenInitialBalanceChanges() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        BankAccount account = new BankAccount("Account", "Bank", BigDecimal.valueOf(50.0), Context.PERSONAL, user);
        account.setCurrentBalance(BigDecimal.valueOf(30.0));
        when(bankAccountRepository.findWithLockByIdInAndUser_IdOrderById(Set.of(bankAccountId), userId))
                .thenReturn(List.of(account));
        when(bankAccountRepository.save(account)).thenReturn(account);

        BankAccountResponse response = bankAccountService.updateBankAccount(userId, bankAccountId, request());

        assertEquals(new BigDecimal("100.00"), response.initialBalance());
        assertEquals(new BigDecimal("80.00"), response.currentBalance());
    }

    @Test
    void shouldTreatMissingInitialBalanceAsZero() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        BankAccount account = new BankAccount("Account", "Bank", null, Context.PERSONAL, user);
        account.setCurrentBalance(BigDecimal.valueOf(30.0));
        when(bankAccountRepository.findWithLockByIdInAndUser_IdOrderById(Set.of(bankAccountId), userId))
                .thenReturn(List.of(account));
        when(bankAccountRepository.save(account)).thenReturn(account);

        BankAccountResponse response = bankAccountService.updateBankAccount(userId, bankAccountId, request());

        assertEquals(new BigDecimal("130.00"), response.currentBalance());
    }

    @Test
    void shouldPreserveInitialBalancePrecisionWhenUpdating() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        BigDecimal initialBalance = new BigDecimal("0.30");
        BankAccountCreateRequest request = new BankAccountCreateRequest(
                "Account", "Bank", initialBalance, Context.PERSONAL);
        BankAccount account = new BankAccount(
                "Account", "Bank", new BigDecimal("0.10"), Context.PERSONAL, user);
        account.setCurrentBalance(new BigDecimal("0.20"));
        when(bankAccountRepository.findWithLockByIdInAndUser_IdOrderById(Set.of(bankAccountId), userId))
                .thenReturn(List.of(account));
        when(bankAccountRepository.save(account)).thenReturn(account);

        BankAccountResponse response = bankAccountService.updateBankAccount(userId, bankAccountId, request);

        assertEquals(new BigDecimal("0.30"), response.initialBalance());
        assertEquals(new BigDecimal("0.40"), response.currentBalance());
    }

    @Test
    void shouldPreserveInitialBalanceTimestampWhenInitialBalanceDoesNotChange() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        BankAccountCreateRequest request = request();
        when(bankAccountRepository.findWithLockByIdInAndUser_IdOrderById(Set.of(bankAccountId), userId))
                .thenReturn(List.of(bankAccount));
        when(bankAccountRepository.save(bankAccount)).thenReturn(bankAccount);
        when(bankAccount.getInitialBalance()).thenReturn(BigDecimal.valueOf(100.0));
        when(bankAccount.getUser()).thenReturn(user);
        when(user.getId()).thenReturn(userId);

        bankAccountService.updateBankAccount(userId, bankAccountId, request);

        verify(bankAccount, org.mockito.Mockito.never()).setInitialBalance(request.initialBalance());
        verify(bankAccount, org.mockito.Mockito.never()).setCurrentBalance(any());
    }

    @Test
    void shouldNotUpdateBankAccountOwnedByAnotherUser() {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        when(bankAccountRepository.findWithLockByIdInAndUser_IdOrderById(Set.of(bankAccountId), userId))
                .thenReturn(List.of());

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
                "Main account",
                "Banco",
                new BigDecimal("100.00"),
                Context.PERSONAL);
    }
}
