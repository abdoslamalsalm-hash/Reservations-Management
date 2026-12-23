package com.example.chalets.repository;

import com.example.chalets.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/** الوصول لجدول expense_items */
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    /** مصروفات فترة معيّنة (غير المحذوفة) بترتيب إضافتها */
    List<Expense> findByPeriodStartAndDeletedFalseOrderByIdAsc(LocalDate periodStart);
}
