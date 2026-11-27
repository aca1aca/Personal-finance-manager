package com.eFinanceGroup10.eFinance.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction extends BaseAudit implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String name;

    /** Positive for income, negative for expenses. */
    @Column(precision = 38, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @ManyToOne(fetch = FetchType.EAGER)
    private Category category;

    @Column
    private LocalDate transactionDate;

    @Column
    private boolean recurring;

    @Enumerated(EnumType.STRING)
    private Frequency frequency;

    @Column
    private LocalDate recurringStartDate;

    @Column
    private LocalDate recurringEndDate;

    @Column
    private LocalDate nextPaymentDate;

    @ManyToOne(fetch = FetchType.EAGER)
    private Wallet wallet;

    /** For a transfer: the matching transaction in the other wallet. */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private Transaction linkedTransaction;

    public Transaction() {}

    /**
     * Creates the next occurrence of a recurring transaction, dated {@code today}.
     * The copy carries the recurrence forward; it stops recurring when the next
     * payment date would fall after the end date.
     */
    public Transaction nextOccurrence(LocalDate today) {
        Transaction copy = new Transaction();
        copy.name = name;
        copy.amount = amount;
        copy.type = type;
        copy.category = category;
        copy.wallet = wallet;
        copy.transactionDate = today;
        copy.frequency = frequency;
        copy.recurringStartDate = recurringStartDate;
        copy.recurringEndDate = recurringEndDate;
        copy.nextPaymentDate = frequency.next(today);
        copy.recurring = recurringEndDate == null || !recurringEndDate.isBefore(copy.nextPaymentDate);
        return copy;
    }

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }

    public boolean isRecurring() { return recurring; }
    public void setRecurring(boolean recurring) { this.recurring = recurring; }

    public Frequency getFrequency() { return frequency; }
    public void setFrequency(Frequency frequency) { this.frequency = frequency; }

    public LocalDate getRecurringStartDate() { return recurringStartDate; }
    public void setRecurringStartDate(LocalDate recurringStartDate) { this.recurringStartDate = recurringStartDate; }

    public LocalDate getRecurringEndDate() { return recurringEndDate; }
    public void setRecurringEndDate(LocalDate recurringEndDate) { this.recurringEndDate = recurringEndDate; }

    public LocalDate getNextPaymentDate() { return nextPaymentDate; }
    public void setNextPaymentDate(LocalDate nextPaymentDate) { this.nextPaymentDate = nextPaymentDate; }

    public Wallet getWallet() { return wallet; }
    public void setWallet(Wallet wallet) { this.wallet = wallet; }

    public Transaction getLinkedTransaction() { return linkedTransaction; }
    public void setLinkedTransaction(Transaction linkedTransaction) { this.linkedTransaction = linkedTransaction; }
}
