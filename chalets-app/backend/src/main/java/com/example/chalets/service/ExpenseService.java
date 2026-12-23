package com.example.chalets.service;

import com.example.chalets.model.Expense;
import com.example.chalets.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** منطق المصروفات */
@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    /** كل مصروفات الفترة */
    public List<Expense> getExpenses(LocalDate periodStart) {
        return expenseRepository.findByPeriodStartAndDeletedFalseOrderByIdAsc(periodStart);
    }

    /** إضافة مصروف */
    public Expense addExpense(LocalDate periodStart, BigDecimal amount, String description) {
        if (periodStart.getDayOfMonth() != BookingService.PERIOD_START_DAY) {
            throw new IllegalArgumentException("الفترة لازم تبدأ يوم 13");
        }
        return expenseRepository.save(new Expense(periodStart, amount, description.trim()));
    }

    /** تعديل السعر والوصف (الفترة ما تتغيّر) */
    public Expense updateExpense(Long id, BigDecimal amount, String description) {
        Expense expense = findExisting(id);
        expense.setAmount(amount);
        expense.setDescription(description.trim());
        return expenseRepository.save(expense);
    }

    /** حذف ناعم: نعلّمه كمحذوف ولا نمسحه */
    public void deleteExpense(Long id) {
        Expense expense = findExisting(id);
        expense.setDeleted(true);
        expenseRepository.save(expense);
    }

    private Expense findExisting(Long id) {
        return expenseRepository.findById(id)
                .filter(expense -> !expense.isDeleted())
                .orElseThrow(() -> new IllegalArgumentException("لا يوجد مصروف بهذا الرقم: " + id));
    }
}
