package com.bastug.pocket_track.dto.user;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DepositRequest(
        @NotNull(message = "Tutar boş olamaz.")
        @DecimalMin(value = "0.01",message = "Tutar 1'den büyük olmalıdır.")
        BigDecimal amount
) {
}
