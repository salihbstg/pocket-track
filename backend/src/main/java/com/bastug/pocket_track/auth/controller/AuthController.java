package com.bastug.pocket_track.auth.controller;

import com.bastug.pocket_track.auth.dto.LoginRequest;
import com.bastug.pocket_track.auth.dto.LoginResponse;
import com.bastug.pocket_track.auth.service.AuthService;
import com.bastug.pocket_track.dto.user.CreateUser;
import com.bastug.pocket_track.dto.user.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }

    @PostMapping("/register")
    ResponseEntity<UserResponse> createUser(@RequestBody @Valid CreateUser createUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.createUser(createUser));
    }

}
