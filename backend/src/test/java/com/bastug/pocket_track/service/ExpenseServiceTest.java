package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.expense.ExpenseRequest;
import com.bastug.pocket_track.dto.expense.ExpenseResponse;
import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.Expense;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.CategoryNotFoundException;
import com.bastug.pocket_track.exception.ExpenseNotFoundException;
import com.bastug.pocket_track.exception.InvalidCredentialsException;
import com.bastug.pocket_track.mapper.ExpenseMapper;
import com.bastug.pocket_track.repository.CategoryRepository;
import com.bastug.pocket_track.repository.ExpenseRepository;
import com.bastug.pocket_track.security.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseMapper expenseMapper;
    @Mock
    private ExpenseRepository expenseRepository;
    @Mock
    private CurrentUserService currentUserService;
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ExpenseService expenseService;

    private User currentUser;
    private Category ownCategory;

    @BeforeEach
    void setUp() {
        currentUser = user(1L, "alice");
        ownCategory = category(10L, "Market", currentUser);
    }

    @Nested
    @DisplayName("createExpense")
    class CreateExpense {

        @Test
        @DisplayName("Kendi kategorisiyle gider oluşturulur; kullanıcı ve kategori sunucu tarafında atanır")
        void createExpense_withOwnCategory_savesExpenseWithCurrentUserAndCategory() {
            // Arrange
            ExpenseRequest request = new ExpenseRequest("Market", "Haftalık", 10L, new BigDecimal("15000.50"));
            Expense mapped = new Expense();
            mapped.setTitle("Market");
            mapped.setAmount(new BigDecimal("15000.50"));
            ExpenseResponse expected = response(1L, "Market", 10L, new BigDecimal("15000.50"));

            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(10L, currentUser)).thenReturn(Optional.of(ownCategory));
            when(expenseMapper.toEntity(request)).thenReturn(mapped);
            when(expenseRepository.save(mapped)).thenReturn(mapped);
            when(expenseMapper.toResponse(mapped)).thenReturn(expected);

            // Act
            ExpenseResponse result = expenseService.createExpense(request);

            // Assert
            assertThat(result).isEqualTo(expected);
            ArgumentCaptor<Expense> saved = ArgumentCaptor.forClass(Expense.class);
            verify(expenseRepository).save(saved.capture());
            assertThat(saved.getValue().getUser()).isSameAs(currentUser);
            assertThat(saved.getValue().getCategory()).isSameAs(ownCategory);
        }

        @Test
        @DisplayName("Başka kullanıcıya ait veya olmayan kategoriyle gider oluşturulamaz")
        void createExpense_withCategoryNotOwnedByUser_throwsAndDoesNotSave() {
            // Arrange
            ExpenseRequest request = new ExpenseRequest("Market", null, 99L, BigDecimal.TEN);
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(99L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> expenseService.createExpense(request))
                    .isInstanceOf(CategoryNotFoundException.class);
            verify(expenseRepository, never()).save(any());
            verify(expenseMapper, never()).toEntity(any());
        }

        @Test
        @DisplayName("Kimliği doğrulanmamış istekte hiçbir veri erişimi yapılmaz")
        void createExpense_whenUnauthenticated_propagatesAndTouchesNoData() {
            // Arrange
            when(currentUserService.findCurrentUser())
                    .thenThrow(new InvalidCredentialsException("Kimlik doğrulaması gerekli."));

            // Act & Assert
            assertThatThrownBy(() -> expenseService.createExpense(
                    new ExpenseRequest("Market", null, 10L, BigDecimal.ONE)))
                    .isInstanceOf(InvalidCredentialsException.class);
            verifyNoInteractions(categoryRepository, expenseRepository, expenseMapper);
        }
    }

    @Nested
    @DisplayName("getExpensesByUser")
    class GetExpensesByUser {

        @Test
        @DisplayName("Yalnızca mevcut kullanıcının giderleri listelenir")
        void getExpensesByUser_returnsOnlyCurrentUsersExpenses() {
            // Arrange
            List<Expense> expenses = List.of(new Expense(), new Expense());
            List<ExpenseResponse> expected = List.of(
                    response(2L, "Kira", 10L, BigDecimal.ONE),
                    response(1L, "Market", 10L, BigDecimal.TEN));
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(expenseRepository.findByUserOrderByCreatedAtDesc(currentUser)).thenReturn(expenses);
            when(expenseMapper.toResponseList(expenses)).thenReturn(expected);

            // Act
            List<ExpenseResponse> result = expenseService.getExpensesByUser();

            // Assert
            assertThat(result).containsExactlyElementsOf(expected);
        }

        @Test
        @DisplayName("Hiç gideri olmayan kullanıcıya boş liste döner")
        void getExpensesByUser_whenNoExpenses_returnsEmptyList() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(expenseRepository.findByUserOrderByCreatedAtDesc(currentUser)).thenReturn(List.of());
            when(expenseMapper.toResponseList(List.of())).thenReturn(List.of());

            // Act
            List<ExpenseResponse> result = expenseService.getExpensesByUser();

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("updateExpense")
    class UpdateExpense {

        @Test
        @DisplayName("Kendi gideri güncellenir; yeni kategori atanır, sahibi değişmez")
        void updateExpense_withOwnExpenseAndCategory_updatesFieldsAndCategory() {
            // Arrange
            Expense existing = expense(5L, currentUser, ownCategory);
            Category newCategory = category(11L, "Ev", currentUser);
            ExpenseRequest request = new ExpenseRequest("Kira", "Aralık", 11L, new BigDecimal("2500.00"));
            ExpenseResponse expected = response(5L, "Kira", 11L, new BigDecimal("2500.00"));

            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(expenseRepository.findByIdAndUser(5L, currentUser)).thenReturn(Optional.of(existing));
            when(categoryRepository.findByIdAndUser(11L, currentUser)).thenReturn(Optional.of(newCategory));
            when(expenseRepository.save(existing)).thenReturn(existing);
            when(expenseMapper.toResponse(existing)).thenReturn(expected);

            // Act
            ExpenseResponse result = expenseService.updateExpense(5L, request);

            // Assert
            assertThat(result).isEqualTo(expected);
            verify(expenseMapper).updateEntity(request, existing);
            assertThat(existing.getCategory()).isSameAs(newCategory);
            assertThat(existing.getUser()).isSameAs(currentUser);
        }

        @Test
        @DisplayName("Başka kullanıcıya ait veya olmayan gider güncellenemez")
        void updateExpense_whenExpenseNotOwnedByUser_throwsAndDoesNotModify() {
            // Arrange
            ExpenseRequest request = new ExpenseRequest("Hack", null, 10L, BigDecimal.ONE);
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(expenseRepository.findByIdAndUser(42L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> expenseService.updateExpense(42L, request))
                    .isInstanceOf(ExpenseNotFoundException.class);
            verifyNoInteractions(categoryRepository, expenseMapper);
            verify(expenseRepository, never()).save(any());
        }

        @Test
        @DisplayName("Gider başka kullanıcının kategorisine taşınamaz; kayıt değişmeden kalır")
        void updateExpense_withCategoryNotOwnedByUser_throwsAndLeavesExpenseUnchanged() {
            // Arrange
            Expense existing = expense(5L, currentUser, ownCategory);
            ExpenseRequest request = new ExpenseRequest("Kira", null, 77L, BigDecimal.ONE);
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(expenseRepository.findByIdAndUser(5L, currentUser)).thenReturn(Optional.of(existing));
            when(categoryRepository.findByIdAndUser(77L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> expenseService.updateExpense(5L, request))
                    .isInstanceOf(CategoryNotFoundException.class);
            verify(expenseMapper, never()).updateEntity(any(), any());
            verify(expenseRepository, never()).save(any());
            assertThat(existing.getCategory()).isSameAs(ownCategory);
        }
    }

    @Nested
    @DisplayName("deleteExpense")
    class DeleteExpense {

        @Test
        @DisplayName("Kendi gideri silinir")
        void deleteExpense_withOwnExpense_deletesIt() {
            // Arrange
            Expense existing = expense(5L, currentUser, ownCategory);
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(expenseRepository.findByIdAndUser(5L, currentUser)).thenReturn(Optional.of(existing));

            // Act
            expenseService.deleteExpense(5L);

            // Assert
            verify(expenseRepository).delete(existing);
        }

        @Test
        @DisplayName("Başka kullanıcıya ait veya olmayan gider silinemez")
        void deleteExpense_whenExpenseNotOwnedByUser_throwsAndDoesNotDelete() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(expenseRepository.findByIdAndUser(42L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> expenseService.deleteExpense(42L))
                    .isInstanceOf(ExpenseNotFoundException.class);
            verify(expenseRepository, never()).delete(any());
        }
    }

    private static User user(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        return user;
    }

    private static Category category(Long id, String name, User owner) {
        Category category = new Category();
        category.setId(id);
        category.setName(name);
        category.setUser(owner);
        return category;
    }

    private static Expense expense(Long id, User owner, Category category) {
        Expense expense = new Expense();
        expense.setId(id);
        expense.setTitle("Market");
        expense.setAmount(BigDecimal.TEN);
        expense.setUser(owner);
        expense.setCategory(category);
        return expense;
    }

    private static ExpenseResponse response(Long id, String title, Long categoryId, BigDecimal amount) {
        return new ExpenseResponse(id, title, null, categoryId, "kategori", amount, Instant.EPOCH);
    }
}
