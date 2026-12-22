package com.bastug.pocket_track.security;

import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.InvalidCredentialsException;
import com.bastug.pocket_track.exception.UserNotFoundException;
import com.bastug.pocket_track.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CurrentUserService currentUserService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("JWT'deki subject'e karşılık gelen kullanıcı döner")
    void findCurrentUser_withValidJwtAuthentication_returnsUserFromSubject() {
        // Arrange
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256").subject("alice").build();
        SecurityContextHolder.getContext().setAuthentication(authenticatedJwt(jwt));
        User alice = new User();
        alice.setUsername("alice");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice));

        // Act
        User result = currentUserService.findCurrentUser();

        // Assert
        assertThat(result).isSameAs(alice);
    }

    @Test
    @DisplayName("Kimlik bilgisi yoksa kimlik doğrulama hatası verilir")
    void findCurrentUser_withoutAuthentication_throwsInvalidCredentials() {
        // Arrange: SecurityContext boş

        // Act & Assert
        assertThatThrownBy(() -> currentUserService.findCurrentUser())
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Kimlik doğrulaması gerekli.");
        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("Doğrulanmamış kimlik bilgisiyle kullanıcı aranmaz")
    void findCurrentUser_withUnauthenticatedToken_throwsInvalidCredentials() {
        // Arrange
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.unauthenticated("alice", "password123"));

        // Act & Assert
        assertThatThrownBy(() -> currentUserService.findCurrentUser())
                .isInstanceOf(InvalidCredentialsException.class);
        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("Token geçerli ama kullanıcı veritabanında yoksa kullanıcı bulunamadı hatası verilir")
    void findCurrentUser_whenUserDeletedAfterTokenIssued_throwsUserNotFound() {
        // Arrange
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256").subject("deleted-user").build();
        SecurityContextHolder.getContext().setAuthentication(authenticatedJwt(jwt));
        when(userRepository.findByUsername("deleted-user")).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> currentUserService.findCurrentUser())
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("deleted-user");
    }

    // Production'daki JwtAuthenticationConverter, token'ı yetki listesi alan constructor ile
    // (authenticated = true) oluşturur. Tek parametreli constructor doğrulanmamış token üretir.
    private static JwtAuthenticationToken authenticatedJwt(Jwt jwt) {
        return new JwtAuthenticationToken(jwt, List.of());
    }
}
