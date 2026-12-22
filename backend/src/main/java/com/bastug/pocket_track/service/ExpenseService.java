package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.expense.ExpenseRequest;
import com.bastug.pocket_track.dto.expense.ExpenseResponse;
import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.Expense;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.CategoryNotFoundException;
import com.bastug.pocket_track.exception.ExpenseNotFoundException;
import com.bastug.pocket_track.mapper.ExpenseMapper;
import com.bastug.pocket_track.repository.CategoryRepository;
import com.bastug.pocket_track.repository.ExpenseRepository;
import com.bastug.pocket_track.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final ExpenseMapper expenseMapper;
    private final ExpenseRepository expenseRepository;
    private final CurrentUserService currentUserService;
    private final CategoryRepository categoryRepository;

    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest expenseRequest) {
        User user = currentUserService.findCurrentUser();
        Category category = findOwnedCategory(expenseRequest.categoryId(), user);

        Expense expense = expenseMapper.toEntity(expenseRequest);
        expense.setUser(user);
        expense.setCategory(category);
        return expenseMapper.toResponse(expenseRepository.save(expense));
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByUser() {
        User user = currentUserService.findCurrentUser();
        return expenseMapper.toResponseList(expenseRepository.findByUserOrderByCreatedAtDesc(user));
    }

    @Transactional
    public ExpenseResponse updateExpense(Long id, ExpenseRequest expenseRequest) {
        User user = currentUserService.findCurrentUser();
        Expense expense = findOwnedExpense(id, user);
        Category category = findOwnedCategory(expenseRequest.categoryId(), user);

        expenseMapper.updateEntity(expenseRequest, expense);
        expense.setCategory(category);
        return expenseMapper.toResponse(expenseRepository.save(expense));
    }

    @Transactional
    public void deleteExpense(Long id) {
        User user = currentUserService.findCurrentUser();
        expenseRepository.delete(findOwnedExpense(id, user));
    }

    private Expense findOwnedExpense(Long id, User user) {
        return expenseRepository.findByIdAndUser(id, user).orElseThrow(ExpenseNotFoundException::new);
    }

    private Category findOwnedCategory(Long categoryId, User user) {
        return categoryRepository.findByIdAndUser(categoryId, user).orElseThrow(CategoryNotFoundException::new);
    }
}
