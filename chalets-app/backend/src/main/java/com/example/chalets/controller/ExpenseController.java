package com.example.chalets.controller;

import com.example.chalets.model.Expense;
import com.example.chalets.service.ExpenseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 *  GET    /api/expenses?periodStart=2026-12-13   -> مصروفات الفترة
 *  POST   /api/expenses                          -> إضافة مصروف
 *  PUT    /api/expenses/{id}                     -> تعديل مصروف
 *  DELETE /api/expenses/{id}                     -> حذف مصروف
 */
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    /** البيانات القادمة من الواجهة عند الإضافة والتعديل */
    public record ExpenseRequest(
            @NotNull(message = "الفترة مطلوبة")
            LocalDate periodStart,

            @NotNull(message = "السعر مطلوب")
            @DecimalMin(value = "0", inclusive = false, message = "السعر يجب أن يكون أكبر من صفر")
            @Digits(integer = 10, fraction = 2, message = "السعر غير صحيح")
            BigDecimal amount,

            @NotBlank(message = "اكتب وصف المصروف")
            @Size(max = 200, message = "الوصف طويل، الحد 200 حرف")
            String description
    ) {
    }

    /** البيانات الراجعة للواجهة */
    public record ExpenseResponse(Long id, BigDecimal amount, String description) {

        static ExpenseResponse from(Expense expense) {
            return new ExpenseResponse(
                    expense.getId(), expense.getAmount(), expense.getDescription());
        }
    }

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    public List<ExpenseResponse> getExpenses(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart
    ) {
        return expenseService.getExpenses(periodStart).stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse addExpense(@Valid @RequestBody ExpenseRequest request) {
        return ExpenseResponse.from(expenseService.addExpense(
                request.periodStart(), request.amount(), request.description()));
    }

    @PutMapping("/{id}")
    public ExpenseResponse updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request
    ) {
        return ExpenseResponse.from(expenseService.updateExpense(
                id, request.amount(), request.description()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
}
