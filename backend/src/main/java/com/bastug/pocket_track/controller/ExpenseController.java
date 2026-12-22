package com.bastug.pocket_track.controller;

import com.bastug.pocket_track.dto.expense.ExpenseResponse;
import com.bastug.pocket_track.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/expense")
@RequiredArgsConstructor
public class ExpenseController {
    private final ExpenseService expenseService;

    @GetMapping
    ResponseEntity<List<ExpenseResponse>> getExpensesByUser() {
        return ResponseEntity.ok(expenseService.getExpensesByUser());
    }

}
