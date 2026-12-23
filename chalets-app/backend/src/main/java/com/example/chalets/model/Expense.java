package com.example.chalets.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * مصروفات فترة محاسبية واحدة (عامة على كل الشاليهات).
 *
 * المفتاح هو تاريخ بداية الفترة (يوم 13)، فيكون لكل فترة صف واحد فقط.
 */
@Entity
@Table(name = "expenses")
public class Expense {

    @Id
    @Column(name = "period_start")
    private LocalDate periodStart;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    /** JPA يحتاج constructor فاضي */
    protected Expense() {
    }

    public Expense(LocalDate periodStart, BigDecimal amount) {
        this.periodStart = periodStart;
        this.amount = amount;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
