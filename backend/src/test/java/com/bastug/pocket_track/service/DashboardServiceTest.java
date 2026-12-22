package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.dashboard.DashboardResponse;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.InvalidCredentialsException;
import com.bastug.pocket_track.repository.ExpenseRepository;
import com.bastug.pocket_track.repository.IncomeRepository;
import com.bastug.pocket_track.security.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private IncomeRepository incomeRepository;
    @Mock
    private ExpenseRepository expenseRepository;
    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private DashboardService dashboardService;

    private User currentUser;

    @BeforeEach
    void setUp() {
        currentUser = new User();
        currentUser.setId(1L);
        currentUser.setUsername("alice");
    }

    @ParameterizedTest(name = "gelir {0} - gider {1} = net {2}")
    @DisplayName("Net durum, mevcut kullanıcının toplam gelirinden toplam giderinin çıkarılmasıyla hesaplanır")
    @CsvSource({
            "15000.00, 4250.75, 10749.25",   // gelir > gider
            "1000.00,  2500.50, -1500.50",   // gider > gelir: net negatif olabilir
            "750.25,   750.25,  0.00",       // eşit
            "0,        0,       0",          // hiç kayıt yok (repository COALESCE ile 0 döner)
            "0.10,     0.20,    -0.10",      // kuruş hassasiyeti, kayan nokta hatası yok
            "99999999999999999.99, 0.01, 99999999999999999.98" // NUMERIC(19,2) üst sınırı
    })
    void getSummary_calculatesNetAsTotalIncomeMinusTotalExpense(String income, String expense, String expectedNet) {
        // Arrange
        when(currentUserService.findCurrentUser()).thenReturn(currentUser);
        when(incomeRepository.sumAmountByUser(currentUser)).thenReturn(new BigDecimal(income));
        when(expenseRepository.sumAmountByUser(currentUser)).thenReturn(new BigDecimal(expense));

        // Act
        DashboardResponse result = dashboardService.getSummary();

        // Assert
        assertThat(result.totalIncome()).isEqualByComparingTo(income);
        assertThat(result.totalExpense()).isEqualByComparingTo(expense);
        assertThat(result.netAmount()).isEqualByComparingTo(expectedNet);
    }

    @Test
    @DisplayName("Kimliği doğrulanmamış istekte toplamlar sorgulanmaz")
    void getSummary_whenUnauthenticated_propagatesAndQueriesNothing() {
        // Arrange
        when(currentUserService.findCurrentUser())
                .thenThrow(new InvalidCredentialsException("Kimlik doğrulaması gerekli."));

        // Act & Assert
        assertThatThrownBy(() -> dashboardService.getSummary())
                .isInstanceOf(InvalidCredentialsException.class);
        verifyNoInteractions(incomeRepository, expenseRepository);
    }
}
