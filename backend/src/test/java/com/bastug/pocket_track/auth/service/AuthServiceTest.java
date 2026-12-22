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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Hatalı kullanıcı adı veya şifre";

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthService authService;

    @Nested
    @DisplayName("login")
    class Login {

        @Test
        @DisplayName("Doğru bilgilerle giriş yapılır; kullanıcı adı boşluk ve büyük harften arındırılarak aranır")
        void login_withValidCredentials_returnsBearerToken() {
            // Arrange
            User user = user("alice", "$2a$hash");
            when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("password123", "$2a$hash")).thenReturn(true);
            when(jwtService.generateToken(user)).thenReturn("jwt-token");
            when(jwtService.getExpirationSeconds()).thenReturn(3600L);

            // Act
            LoginResponse result = authService.login(new LoginRequest("  Alice ", "password123"));

            // Assert
            assertThat(result).isEqualTo(new LoginResponse("jwt-token", "Bearer", 3600L));
        }

        @Test
        @DisplayName("Yanlış şifrede token üretilmez")
        void login_withWrongPassword_throwsInvalidCredentialsAndIssuesNoToken() {
            // Arrange
            User user = user("alice", "$2a$hash");
            when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("wrong-pass", "$2a$hash")).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> authService.login(new LoginRequest("alice", "wrong-pass")))
                    .isInstanceOf(InvalidCredentialsException.class)
                    .hasMessage(INVALID_CREDENTIALS_MESSAGE);
            verifyNoInteractions(jwtService);
        }

        @Test
        @DisplayName("Olmayan kullanıcıda yanlış şifreyle aynı hata döner (kullanıcı adı ifşa edilmez)")
        void login_withUnknownUsername_throwsSameErrorAsWrongPassword() {
            // Arrange
            when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> authService.login(new LoginRequest("ghost", "password123")))
                    .isInstanceOf(InvalidCredentialsException.class)
                    .hasMessage(INVALID_CREDENTIALS_MESSAGE);
            verifyNoInteractions(passwordEncoder, jwtService);
        }

        @Test
        @DisplayName("Kullanıcı adı normalizasyonu sistem diline bağlı değildir (Türkçe 'I' sorunu)")
        void login_underTurkishDefaultLocale_normalizesUsernameLocaleIndependently() {
            // Arrange
            Locale original = Locale.getDefault();
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            try {
                when(userRepository.findByUsername("ilker")).thenReturn(Optional.empty());

                // Act & Assert
                // tr-TR'de "ILKER".toLowerCase() "ılker" olur; Locale.ROOT kullanıldığı için "ilker" aranmalı.
                assertThatThrownBy(() -> authService.login(new LoginRequest("ILKER", "password123")))
                        .isInstanceOf(InvalidCredentialsException.class);
                verify(userRepository).findByUsername("ilker");
            } finally {
                Locale.setDefault(original);
            }
        }
    }

    @Nested
    @DisplayName("createUser")
    class CreateUserTests {

        @Test
        @DisplayName("Yeni kullanıcı normalize edilmiş adla ve hash'lenmiş şifreyle kaydedilir")
        void createUser_withNewUsername_savesNormalizedUsernameAndEncodedPassword() {
            // Arrange
            CreateUser request = new CreateUser("  Alice ", "password123");
            User mapped = user("  Alice ", "password123");
            UserResponse expected = new UserResponse(1L, "alice");
            when(userRepository.existsByUsername("alice")).thenReturn(false);
            when(userMapper.toEntity(request)).thenReturn(mapped);
            when(passwordEncoder.encode("password123")).thenReturn("$2a$encoded");
            when(userRepository.save(mapped)).thenReturn(mapped);
            when(userMapper.toResponse(mapped)).thenReturn(expected);

            // Act
            UserResponse result = authService.createUser(request);

            // Assert
            assertThat(result).isEqualTo(expected);
            ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(saved.capture());
            assertThat(saved.getValue().getUsername()).isEqualTo("alice");
            assertThat(saved.getValue().getPassword())
                    .isEqualTo("$2a$encoded")
                    .isNotEqualTo("password123");
        }

        @Test
        @DisplayName("Aynı kullanıcı adı farklı büyük/küçük harf veya boşlukla tekrar kaydedilemez")
        void createUser_withExistingUsernameInDifferentCase_throwsAndDoesNotSave() {
            // Arrange
            when(userRepository.existsByUsername("alice")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> authService.createUser(new CreateUser(" ALICE ", "password123")))
                    .isInstanceOf(UserAlreadyExistsException.class);
            verify(userRepository, never()).save(any());
            verify(passwordEncoder, never()).encode(anyString());
        }
    }

    private static User user(String username, String password) {
        User user = new User();
        user.setId(1L);
        user.setUsername(username);
        user.setPassword(password);
        return user;
    }
}
