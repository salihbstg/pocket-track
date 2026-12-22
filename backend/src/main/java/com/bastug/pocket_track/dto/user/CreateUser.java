package com.bastug.pocket_track.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUser(
        @NotBlank(message = "Kullanıcı adı boş olamaz.")
        @Size(min = 3, max = 30, message = "Kullanıcı adı 3-30 karakter aralığında olmalıdır.")
        String username,
        @NotBlank(message = "Şifre boş olamaz.")
        @Size(min = 8, max = 72, message = "Şifre 8-72 karakter aralığında olmalıdır.")
        String password
) {
}
