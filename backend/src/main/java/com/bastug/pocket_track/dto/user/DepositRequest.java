package com.bastug.pocket_track.dto.user;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DepositRequest(
        @NotNull(message = "Tutar boş olamaz.")
        @DecimalMin(value = "0.01", message = "Tutar 0'dan büyük olmalıdır.")
        @Digits(integer = 17, fraction = 2, message = "Tutar en fazla 2 ondalık basamak içerebilir.")
        BigDecimal amount
) {
}
