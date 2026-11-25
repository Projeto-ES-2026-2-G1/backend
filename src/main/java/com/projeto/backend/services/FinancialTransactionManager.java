package com.projeto.backend.services;

import com.projeto.backend.dto.FinancialTransactionRequest;
import com.projeto.backend.exception.BusinessRuleException;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.Category;
import com.projeto.backend.model.Expense;
import com.projeto.backend.model.FinancialTransaction;
import com.projeto.backend.repository.BankAccountRepository;
import com.projeto.backend.repository.CategoryRepository;
import com.projeto.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class FinancialTransactionManager {

    static final Comparator<FinancialTransaction> MOST_RECENT_FIRST = Comparator
            .comparing(FinancialTransaction::getDate)
            .thenComparing(FinancialTransaction::getId)
            .reversed();

    private final BankAccountRepository bankAccountRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public FinancialTransactionManager(
            BankAccountRepository bankAccountRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {
        this.bankAccountRepository = bankAccountRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public void register(UUID userId, FinancialTransaction transaction, FinancialTransactionRequest request) {
        BankAccount bankAccount = lockBankAccounts(userId, Set.of(request.bankAccountId()))
                .get(request.bankAccountId());
        Category category = findCategory(userId, request);

        fill(transaction, request, category, bankAccount);
        addToBalance(bankAccount, balanceImpact(transaction));
    }

    public void change(UUID userId, FinancialTransaction transaction, FinancialTransactionRequest request) {
        UUID previousAccountId = transaction.getBankAccount().getId();
        Map<UUID, BankAccount> bankAccounts = lockBankAccounts(
                userId, new HashSet<>(List.of(previousAccountId, request.bankAccountId())));
        Category category = findCategory(userId, request);
        BankAccount bankAccount = bankAccounts.get(request.bankAccountId());

        addToBalance(bankAccounts.get(previousAccountId), balanceImpact(transaction).negate());
        fill(transaction, request, category, bankAccount);
        addToBalance(bankAccount, balanceImpact(transaction));
    }

    public void revert(UUID userId, FinancialTransaction transaction) {
        UUID bankAccountId = transaction.getBankAccount().getId();
        BankAccount bankAccount = lockBankAccounts(userId, Set.of(bankAccountId)).get(bankAccountId);

        addToBalance(bankAccount, balanceImpact(transaction).negate());
    }

    public void requireUser(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found: " + userId);
        }
    }

    public void requireValidPeriod(UUID userId, UUID bankAccountId, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessRuleException("Start date must not be after end date");
        }
        if (bankAccountRepository.findByIdAndUser_Id(bankAccountId, userId).isEmpty()) {
            throw bankAccountNotFound(bankAccountId);
        }
    }

    private Map<UUID, BankAccount> lockBankAccounts(UUID userId, Set<UUID> bankAccountIds) {
        Map<UUID, BankAccount> bankAccounts = bankAccountRepository
                .findWithLockByIdInAndUser_IdOrderById(bankAccountIds, userId)
                .stream()
                .collect(Collectors.toMap(BankAccount::getId, Function.identity()));

        for (UUID bankAccountId : bankAccountIds) {
            if (!bankAccounts.containsKey(bankAccountId)) {
                throw bankAccountNotFound(bankAccountId);
            }
        }
        return bankAccounts;
    }

    private Category findCategory(UUID userId, FinancialTransactionRequest request) {
        String name = request.category().trim();
        return categoryRepository.findAvailableCategories(request.context(), userId)
                .stream()
                .filter(category -> category.getType() == request.categoryType())
                .filter(category -> category.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException(
                        "Category is not available for context " + request.context() + ": " + name));
    }

    private void fill(
            FinancialTransaction transaction,
            FinancialTransactionRequest request,
            Category category,
            BankAccount bankAccount) {
        transaction.setAmount(request.amount());
        transaction.setDate(request.date());
        transaction.setDescription(request.description().trim());
        transaction.setCategory(category.getName());
        transaction.setCategoryType(category.getType());
        transaction.setContext(request.context());
        transaction.setBankAccount(bankAccount);
    }

    private BigDecimal balanceImpact(FinancialTransaction transaction) {
        return transaction instanceof Expense ? transaction.getAmount().negate() : transaction.getAmount();
    }

    private void addToBalance(BankAccount bankAccount, BigDecimal value) {
        bankAccount.setCurrentBalance(
                BigDecimal.valueOf(bankAccount.getCurrentBalance()).add(value).doubleValue());
    }

    private EntityNotFoundException bankAccountNotFound(UUID bankAccountId) {
        return new EntityNotFoundException("Bank account not found for user: " + bankAccountId);
    }
}
