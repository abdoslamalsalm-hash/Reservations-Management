package com.example.chalets.repository;

import com.example.chalets.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

/** الحفظ والقراءة من جدول expenses — Spring يولّد الكود تلقائيًا */
public interface ExpenseRepository extends JpaRepository<Expense, LocalDate> {
}
