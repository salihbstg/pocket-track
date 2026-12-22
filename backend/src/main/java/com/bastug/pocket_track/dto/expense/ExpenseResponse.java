package com.bastug.pocket_track.dto.expense;

import java.math.BigDecimal;
import java.time.Instant;

public record ExpenseResponse(
        Long id,
        String title,
        String description,
        Long categoryId,
        String categoryName,
        BigDecimal amount,
        Instant createdAt
) {
}
