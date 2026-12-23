package com.example.chalets.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * مصروف واحد (مثال: كهرباء 500 ريال).
 *
 * المصروفات عامة على كل الشاليهات، وكل مصروف تابع لفترة محاسبية واحدة
 * نعرفها من تاريخ بدايتها (يوم 13).
 */
@Entity
@Table(name = "expense_items")
public class Expense {

    /** المعرّف، يزيد تلقائيًا من قاعدة البيانات */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** بداية الفترة التي يتبعها المصروف */
    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    /** المبلغ بالريال */
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    /** على إيش انصرف المبلغ */
    @Column(name = "description", nullable = false, length = 200)
    private String description;

    /** حذف ناعم مثل الحجوزات: يختفي من الواجهة ويبقى محفوظًا */
    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    /** JPA يحتاج constructor فاضي */
    public Expense() {
    }

    public Expense(LocalDate periodStart, BigDecimal amount, String description) {
        this.periodStart = periodStart;
        this.amount = amount;
        this.description = description;
    }

    // ===== Getters & Setters =====

    public Long getId() {
        return id;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
