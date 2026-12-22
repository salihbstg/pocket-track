package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.dashboard.DashboardResponse;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.repository.ExpenseRepository;
import com.bastug.pocket_track.repository.IncomeRepository;
import com.bastug.pocket_track.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;
    private final CurrentUserService currentUserService;

    // Net durum saklanmaz; her istekte gelir ve gider kayıtlarından hesaplanır.
    @Transactional(readOnly = true)
    public DashboardResponse getSummary() {
        User user = currentUserService.findCurrentUser();
        BigDecimal totalIncome = incomeRepository.sumAmountByUser(user);
        BigDecimal totalExpense = expenseRepository.sumAmountByUser(user);
        return new DashboardResponse(totalIncome, totalExpense, totalIncome.subtract(totalExpense));
    }
}
