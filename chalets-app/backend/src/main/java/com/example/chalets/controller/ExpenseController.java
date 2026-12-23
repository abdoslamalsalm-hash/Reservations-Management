package com.example.chalets.controller;

import com.example.chalets.service.ExpenseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 *  GET /api/expenses?periodStart=2026-12-13   -> مصروفات الفترة
 *  PUT /api/expenses                          -> حفظ مصروفات الفترة
 */
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    /** شكل البيانات في الطلب والرد */
    public record ExpenseData(
            @NotNull(message = "الفترة مطلوبة")
            LocalDate periodStart,

            @NotNull(message = "المبلغ مطلوب")
            @DecimalMin(value = "0", message = "المصروفات ما تكون بالسالب")
            @Digits(integer = 10, fraction = 2, message = "المبلغ غير صحيح")
            BigDecimal amount
    ) {
    }

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    public ExpenseData get(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart
    ) {
        return new ExpenseData(periodStart, expenseService.getAmount(periodStart));
    }

    @PutMapping
    public ExpenseData save(@Valid @RequestBody ExpenseData data) {
        BigDecimal saved = expenseService.saveAmount(data.periodStart(), data.amount());
        return new ExpenseData(data.periodStart(), saved);
    }
}
