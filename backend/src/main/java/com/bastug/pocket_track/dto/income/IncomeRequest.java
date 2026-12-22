package com.bastug.pocket_track.dto.income;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record IncomeRequest(
        @NotBlank(message = "Başlık boş olamaz.")
        String title,

        String description,

        @NotNull(message = "Kategori id'si boş olamaz.")
        Long categoryId,

        @NotNull(message = "Tutar boş olamaz.")
        @DecimalMin(value = "0.01", message = "Tutar 0'dan büyük olmalıdır.")
        @Digits(integer = 17, fraction = 2, message = "Tutar en fazla 2 ondalık basamak içerebilir.")
        BigDecimal amount
) {
}
