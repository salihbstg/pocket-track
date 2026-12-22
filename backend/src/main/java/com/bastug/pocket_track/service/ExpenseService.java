package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.expense.ExpenseRequest;
import com.bastug.pocket_track.dto.expense.ExpenseResponse;
import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.Expense;
import com.bastug.pocket_track.exception.CategoryNotFoundException;
import com.bastug.pocket_track.mapper.ExpenseMapper;
import com.bastug.pocket_track.repository.CategoryRepository;
import com.bastug.pocket_track.repository.ExpenseRepository;
import com.bastug.pocket_track.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final ExpenseMapper expenseMapper;
    private final ExpenseRepository expenseRepository;
    private final CurrentUserService currentUserService;
    private final CategoryRepository categoryRepository;

    public ExpenseResponse createExpense(ExpenseRequest expenseRequest) {
        Expense expense = expenseMapper.toEntity(expenseRequest);
        expense.setUser(currentUserService.findCurrentUser());
        Category category = categoryRepository.findById(expenseRequest.categoryId()).orElseThrow(CategoryNotFoundException::new);
        expense.setCategory(category);
        Expense savedExpense = expenseRepository.save(expense);
        return expenseMapper.toResponse(savedExpense);
    }


    public List<ExpenseResponse> getExpensesByUser() {
        List<Expense> expenseResponses = expenseRepository.findByUser(currentUserService.findCurrentUser());
        return expenseMapper.toResponseList(expenseResponses);
    }
}
