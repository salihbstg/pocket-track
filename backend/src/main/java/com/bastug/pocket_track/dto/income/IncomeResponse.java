package com.bastug.pocket_track.dto.income;

import java.math.BigDecimal;
import java.time.Instant;

public record IncomeResponse(
        Long id,
        String title,
        String description,
        Long categoryId,
        String categoryName,
        BigDecimal amount,
        Instant createdAt
) {
}
