package com.bastug.pocket_track.auth.service;

import com.bastug.pocket_track.auth.dto.LoginRequest;
import com.bastug.pocket_track.auth.dto.LoginResponse;
import com.bastug.pocket_track.dto.user.CreateUser;
import com.bastug.pocket_track.dto.user.UserResponse;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.InvalidCredentialsException;
import com.bastug.pocket_track.exception.UserAlreadyExistsException;
import com.bastug.pocket_track.mapper.UserMapper;
import com.bastug.pocket_track.repository.UserRepository;
import com.bastug.pocket_track.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByUsername(normalize(loginRequest.username()))
                .orElseThrow(() -> new InvalidCredentialsException("Hatalı kullanıcı adı veya şifre"));
        if (!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Hatalı kullanıcı adı veya şifre");
        }
        return new LoginResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpirationSeconds()
        );
    }

    public UserResponse createUser(CreateUser createUser) {
        String username = normalize(createUser.username());
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException();
        }
        User user = userMapper.toEntity(createUser);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(createUser.password()));
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    private static String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }
}
