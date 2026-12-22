package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.user.DepositRequest;
import com.bastug.pocket_track.dto.expense.ExpenseRequest;
import com.bastug.pocket_track.dto.expense.ExpenseResponse;
import com.bastug.pocket_track.dto.user.UserResponse;
import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.CategoryNotFoundException;
import com.bastug.pocket_track.exception.InsufficientBalanceException;
import com.bastug.pocket_track.exception.UserNotFoundException;
import com.bastug.pocket_track.mapper.ExpenseMapper;
import com.bastug.pocket_track.mapper.UserMapper;
import com.bastug.pocket_track.repository.CategoryRepository;
import com.bastug.pocket_track.repository.UserRepository;
import com.bastug.pocket_track.security.CurrentUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ExpenseService expenseService;
    private final CurrentUserService currentUserService;
    private final CategoryRepository categoryRepository;

    public UserResponse getMe() {
        return userMapper.toResponse(currentUserService.findCurrentUser());
    }

    public UserResponse deposit(DepositRequest depositRequest) {
        User user = currentUserService.findCurrentUser();
        user.setBalance(user.getBalance().add(depositRequest.amount()));
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public ExpenseResponse expense(ExpenseRequest expenseRequest) {
        User user = currentUserService.findCurrentUser();
        Category category=categoryRepository.findById(expenseRequest.categoryId()).orElseThrow(CategoryNotFoundException::new);
        if(user.getBalance().compareTo(expenseRequest.amount())<0){
            throw new InsufficientBalanceException();
        }
        if(!Objects.equals(user.getId(), category.getUser().getId())){
            throw new CategoryNotFoundException();
        }
        user.setBalance(user.getBalance().subtract(expenseRequest.amount()));
        userRepository.save(user);
        return (expenseService.createExpense(expenseRequest));
    }


}
