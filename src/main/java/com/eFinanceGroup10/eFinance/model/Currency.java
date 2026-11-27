package com.eFinanceGroup10.eFinance.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "currencies")
public class Currency extends BaseAudit implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ISO-style code, e.g. EUR, USD, RSD. */
    @Column(unique = true)
    private String code;

    /** Value of one unit in EUR (EUR is the base currency). Six decimals so rates like 0.085 are kept exactly. */
    @Column(precision = 19, scale = 6)
    private BigDecimal rateToEur;

    @OneToMany(mappedBy = "currency", fetch = FetchType.LAZY)
    private Set<Wallet> wallets = new HashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public BigDecimal getRateToEur() { return rateToEur; }
    public void setRateToEur(BigDecimal rateToEur) { this.rateToEur = rateToEur; }
}
