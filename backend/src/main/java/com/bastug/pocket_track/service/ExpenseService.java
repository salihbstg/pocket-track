package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.expense.ExpenseRequest;
import com.bastug.pocket_track.dto.expense.ExpenseResponse;
import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.Expense;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.CategoryNotFoundException;
import com.bastug.pocket_track.exception.InsufficientBalanceException;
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
        Category category = categoryRepository.findByIdAndUser(expenseRequest.categoryId(), user)
                .orElseThrow(CategoryNotFoundException::new);
        if (user.getBalance().compareTo(expenseRequest.amount()) < 0) {
            throw new InsufficientBalanceException();
        }
        user.setBalance(user.getBalance().subtract(expenseRequest.amount()));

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
}
