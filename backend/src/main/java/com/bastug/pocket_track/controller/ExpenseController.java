package com.bastug.pocket_track.controller;

import com.bastug.pocket_track.dto.expense.ExpenseRequest;
import com.bastug.pocket_track.dto.expense.ExpenseResponse;
import com.bastug.pocket_track.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {
    private final ExpenseService expenseService;

    @GetMapping
    ResponseEntity<List<ExpenseResponse>> getExpensesByUser() {
        return ResponseEntity.ok(expenseService.getExpensesByUser());
    }

    @PostMapping
    ResponseEntity<ExpenseResponse> createExpense(@RequestBody @Valid ExpenseRequest expenseRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(expenseService.createExpense(expenseRequest));
    }

    @PutMapping("/{id}")
    ResponseEntity<ExpenseResponse> updateExpense(@PathVariable Long id, @RequestBody @Valid ExpenseRequest expenseRequest) {
        return ResponseEntity.ok(expenseService.updateExpense(id, expenseRequest));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
}
