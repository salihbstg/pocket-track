package com.bastug.pocket_track.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUser(
        @NotBlank(message = "Kullanıcı adı boş olamaz.")
        String username,
        @Size(min = 5, max = 15,message = "Şifre 5-15 karakter aralığında olmalıdır.")
        @NotBlank(message = "Şifre boş olamaz.")
        String password
) {
}
