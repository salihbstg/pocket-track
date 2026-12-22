package com.bastug.pocket_track.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
        @NotBlank(message = "Kategori adı boş olamaz.")
        @Size(max = 100, message = "Kategori adı en fazla 100 karakter olabilir.")
        String name
) {
}
