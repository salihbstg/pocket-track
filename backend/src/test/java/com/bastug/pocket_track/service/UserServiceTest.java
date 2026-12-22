package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.user.UserResponse;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.UserNotFoundException;
import com.bastug.pocket_track.mapper.UserMapper;
import com.bastug.pocket_track.security.CurrentUserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("Mevcut kullanıcının bilgileri döner")
    void getMe_returnsCurrentUser() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        UserResponse expected = new UserResponse(1L, "alice");
        when(currentUserService.findCurrentUser()).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(expected);

        // Act
        UserResponse result = userService.getMe();

        // Assert
        assertThat(result).isEqualTo(expected);
    }

    @Test
    @DisplayName("Token geçerli ama kullanıcı artık yoksa hata yayılır")
    void getMe_whenUserNoLongerExists_propagatesUserNotFound() {
        // Arrange
        when(currentUserService.findCurrentUser()).thenThrow(new UserNotFoundException("alice"));

        // Act & Assert
        assertThatThrownBy(() -> userService.getMe())
                .isInstanceOf(UserNotFoundException.class);
        verifyNoInteractions(userMapper);
    }
}
