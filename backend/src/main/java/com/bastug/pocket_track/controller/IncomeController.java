package com.bastug.pocket_track.controller;

import com.bastug.pocket_track.dto.income.IncomeRequest;
import com.bastug.pocket_track.dto.income.IncomeResponse;
import com.bastug.pocket_track.service.IncomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incomes")
@RequiredArgsConstructor
public class IncomeController {

    private final IncomeService incomeService;

    @GetMapping
    ResponseEntity<List<IncomeResponse>> getIncomesByUser() {
        return ResponseEntity.ok(incomeService.getIncomesByUser());
    }

    @PostMapping
    ResponseEntity<IncomeResponse> createIncome(@RequestBody @Valid IncomeRequest incomeRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(incomeService.createIncome(incomeRequest));
    }

    @PutMapping("/{id}")
    ResponseEntity<IncomeResponse> updateIncome(@PathVariable Long id, @RequestBody @Valid IncomeRequest incomeRequest) {
        return ResponseEntity.ok(incomeService.updateIncome(id, incomeRequest));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteIncome(@PathVariable Long id) {
        incomeService.deleteIncome(id);
        return ResponseEntity.noContent().build();
    }
}
