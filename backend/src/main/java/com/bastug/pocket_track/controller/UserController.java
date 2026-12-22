package com.bastug.pocket_track.controller;

import com.bastug.pocket_track.dto.user.DepositRequest;
import com.bastug.pocket_track.dto.expense.ExpenseRequest;
import com.bastug.pocket_track.dto.expense.ExpenseResponse;
import com.bastug.pocket_track.dto.user.UserResponse;
import com.bastug.pocket_track.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    ResponseEntity<UserResponse> getMe(){
        return ResponseEntity.ok(userService.getMe());
    }

    @PostMapping("/deposit")
    ResponseEntity<UserResponse> deposit(@RequestBody @Valid DepositRequest depositRequest){
        return ResponseEntity.ok(userService.deposit(depositRequest));
    }

    @PostMapping("/expense")
    ResponseEntity<ExpenseResponse> expense(@RequestBody @Valid ExpenseRequest expenseRequest){
        return ResponseEntity.ok(userService.expense(expenseRequest));
    }

}
