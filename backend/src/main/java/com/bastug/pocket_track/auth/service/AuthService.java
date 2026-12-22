package com.bastug.pocket_track.auth.service;

import com.bastug.pocket_track.auth.dto.LoginRequest;
import com.bastug.pocket_track.auth.dto.LoginResponse;
import com.bastug.pocket_track.dto.user.CreateUser;
import com.bastug.pocket_track.dto.user.UserResponse;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.InvalidCredentialsException;
import com.bastug.pocket_track.exception.UserAlreadyExitsException;
import com.bastug.pocket_track.exception.UserNotFoundException;
import com.bastug.pocket_track.mapper.UserMapper;
import com.bastug.pocket_track.repository.UserRepository;
import com.bastug.pocket_track.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Value("${security.jwt.expiration}")
    private long expiration;

    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByUsername(loginRequest.username()).orElseThrow(() -> new InvalidCredentialsException("Hatalı kullanıcı adı veya şifre"));
        if (passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            return new LoginResponse(
                    jwtService.generateToken(user),
                    "Bearer",
                    expiration / 1000
            );
        } else {
            throw new InvalidCredentialsException("Hatalı kullanıcı adı veya şifre");
        }

    }

    public UserResponse createUser(CreateUser createUser) {
        if (userRepository.existsByUsername(createUser.username())) {
            throw new UserAlreadyExitsException();
        }
        User user = userMapper.toEntity(createUser);
        user.setPassword(passwordEncoder.encode(createUser.password()));
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }
}
