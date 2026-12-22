package com.bastug.pocket_track.dto.expense;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ExpenseRequest(
        @NotBlank(message = "Başlık boş olamaz.")
        String title,
        String description,
        @NotNull(message = "Kategori id'si boş olamaz.")
        int categoryId,
        @NotNull(message = "Tutar boş olamaz.")
        @DecimalMin(value = "0.01",message = "Tutar 0'dan büyük olmalıdır.")
        BigDecimal amount
) {
}
