package com.example.chalets.service;

import com.example.chalets.model.Expense;
import com.example.chalets.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

/** منطق المصروفات */
@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    /** مصروفات الفترة، أو صفر إذا ما انكتب لها شيء */
    public BigDecimal getAmount(LocalDate periodStart) {
        return expenseRepository.findById(periodStart)
                .map(Expense::getAmount)
                .orElse(BigDecimal.ZERO);
    }

    /** يحفظ مبلغ الفترة (يضيف صف جديد أو يستبدل القديم) */
    public BigDecimal saveAmount(LocalDate periodStart, BigDecimal amount) {
        if (periodStart.getDayOfMonth() != BookingService.PERIOD_START_DAY) {
            throw new IllegalArgumentException("الفترة لازم تبدأ يوم 13");
        }
        expenseRepository.save(new Expense(periodStart, amount));
        return amount;
    }
}
