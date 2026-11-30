package com.projeto.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "bank_accounts")
public class BankAccount {

    @Id
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String name;

    @Size(max = 120)
    @Column(length = 120)
    private String financialInstitution;

    @Column()
    private Double initialBalance;

    @NotNull 
    @Column(name = "current_balance", nullable = false)
    private BigDecimal currentBalance;

    @NotNull
    @Column (name = "initial_balance_updated_at", nullable = false)
    private Instant initialBalanceUpdatedAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "context", nullable = false, length = 80)
    private Context context;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    protected BankAccount() {
    }

    public BankAccount(
            String name,
            String financialInstitution,
            Double initialBalance,
            Context context,
            User user) {
        this.name = name;
        this.financialInstitution = financialInstitution;
        this.initialBalance = initialBalance;
        this.initialBalanceUpdatedAt = Instant.now();
        this.currentBalance = initialBalance == null ? null : BigDecimal.valueOf(initialBalance);
        this.context = context;
        this.user = user;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }

    public String getFinancialInstitution() {
        return financialInstitution;
    }

    public void setFinancialInstitution(String financialInstitution) {
        this.financialInstitution = financialInstitution;
    }

    public Double getInitialBalance() {
        return initialBalance;
    }

    public void setInitialBalance(Double initialBalance) {
        this.initialBalance = initialBalance;
        this.initialBalanceUpdatedAt = Instant.now();
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(BigDecimal currentBalance) {
        this.currentBalance = currentBalance;
    }

    public Instant getInitialBalanceUpdatedAt() {
        return initialBalanceUpdatedAt;
    }

    public Context getContext() {
        return context;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public User getUser() {
        return user;
    }
}
