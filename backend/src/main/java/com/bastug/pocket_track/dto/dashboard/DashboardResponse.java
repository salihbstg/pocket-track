package com.bastug.pocket_track.dto.dashboard;

import java.math.BigDecimal;

public record DashboardResponse(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal netAmount
) {
}
