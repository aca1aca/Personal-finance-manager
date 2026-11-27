package com.eFinanceGroup10.eFinance.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/** A savings target attached to one wallet. The wallet owns the relationship. */
@Entity
@Table(name = "savings_goals")
public class SavingsGoal implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Target amount in the wallet's currency. */
    @Column(precision = 38, scale = 2)
    private BigDecimal targetAmount;

    @Column
    private LocalDate deadline;

    @OneToOne(mappedBy = "savingsGoal")
    private Wallet wallet;

    public Long getId() { return id; }

    public BigDecimal getTargetAmount() { return targetAmount; }
    public void setTargetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public Wallet getWallet() { return wallet; }
    public void setWallet(Wallet wallet) { this.wallet = wallet; }
}
