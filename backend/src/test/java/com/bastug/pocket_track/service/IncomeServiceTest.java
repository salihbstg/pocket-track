package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.income.IncomeRequest;
import com.bastug.pocket_track.dto.income.IncomeResponse;
import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.Income;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.CategoryNotFoundException;
import com.bastug.pocket_track.exception.IncomeNotFoundException;
import com.bastug.pocket_track.exception.InvalidCredentialsException;
import com.bastug.pocket_track.mapper.IncomeMapper;
import com.bastug.pocket_track.repository.CategoryRepository;
import com.bastug.pocket_track.repository.IncomeRepository;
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
class IncomeServiceTest {

    @Mock
    private IncomeMapper incomeMapper;
    @Mock
    private IncomeRepository incomeRepository;
    @Mock
    private CurrentUserService currentUserService;
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private IncomeService incomeService;

    private User currentUser;
    private Category ownCategory;

    @BeforeEach
    void setUp() {
        currentUser = user(1L, "alice");
        ownCategory = category(10L, "Maaş", currentUser);
    }

    @Nested
    @DisplayName("createIncome")
    class CreateIncome {

        @Test
        @DisplayName("Kendi kategorisiyle gelir oluşturulur; kullanıcı ve kategori sunucu tarafında atanır")
        void createIncome_withOwnCategory_savesIncomeWithCurrentUserAndCategory() {
            // Arrange
            IncomeRequest request = new IncomeRequest("Maaş", "Aralık", 10L, new BigDecimal("15000.50"));
            Income mapped = new Income();
            mapped.setTitle("Maaş");
            mapped.setAmount(new BigDecimal("15000.50"));
            IncomeResponse expected = response(1L, "Maaş", 10L, new BigDecimal("15000.50"));

            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(10L, currentUser)).thenReturn(Optional.of(ownCategory));
            when(incomeMapper.toEntity(request)).thenReturn(mapped);
            when(incomeRepository.save(mapped)).thenReturn(mapped);
            when(incomeMapper.toResponse(mapped)).thenReturn(expected);

            // Act
            IncomeResponse result = incomeService.createIncome(request);

            // Assert
            assertThat(result).isEqualTo(expected);
            ArgumentCaptor<Income> saved = ArgumentCaptor.forClass(Income.class);
            verify(incomeRepository).save(saved.capture());
            assertThat(saved.getValue().getUser()).isSameAs(currentUser);
            assertThat(saved.getValue().getCategory()).isSameAs(ownCategory);
        }

        @Test
        @DisplayName("Başka kullanıcıya ait veya olmayan kategoriyle gelir oluşturulamaz")
        void createIncome_withCategoryNotOwnedByUser_throwsAndDoesNotSave() {
            // Arrange
            IncomeRequest request = new IncomeRequest("Maaş", null, 99L, BigDecimal.TEN);
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(99L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> incomeService.createIncome(request))
                    .isInstanceOf(CategoryNotFoundException.class);
            verify(incomeRepository, never()).save(any());
            verify(incomeMapper, never()).toEntity(any());
        }

        @Test
        @DisplayName("Kimliği doğrulanmamış istekte hiçbir veri erişimi yapılmaz")
        void createIncome_whenUnauthenticated_propagatesAndTouchesNoData() {
            // Arrange
            when(currentUserService.findCurrentUser())
                    .thenThrow(new InvalidCredentialsException("Kimlik doğrulaması gerekli."));

            // Act & Assert
            assertThatThrownBy(() -> incomeService.createIncome(
                    new IncomeRequest("Maaş", null, 10L, BigDecimal.ONE)))
                    .isInstanceOf(InvalidCredentialsException.class);
            verifyNoInteractions(categoryRepository, incomeRepository, incomeMapper);
        }
    }

    @Nested
    @DisplayName("getIncomesByUser")
    class GetIncomesByUser {

        @Test
        @DisplayName("Yalnızca mevcut kullanıcının gelirleri listelenir")
        void getIncomesByUser_returnsOnlyCurrentUsersIncomes() {
            // Arrange
            List<Income> incomes = List.of(new Income(), new Income());
            List<IncomeResponse> expected = List.of(
                    response(2L, "Prim", 10L, BigDecimal.ONE),
                    response(1L, "Maaş", 10L, BigDecimal.TEN));
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(incomeRepository.findByUserOrderByCreatedAtDesc(currentUser)).thenReturn(incomes);
            when(incomeMapper.toResponseList(incomes)).thenReturn(expected);

            // Act
            List<IncomeResponse> result = incomeService.getIncomesByUser();

            // Assert
            assertThat(result).containsExactlyElementsOf(expected);
        }

        @Test
        @DisplayName("Hiç geliri olmayan kullanıcıya boş liste döner")
        void getIncomesByUser_whenNoIncomes_returnsEmptyList() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(incomeRepository.findByUserOrderByCreatedAtDesc(currentUser)).thenReturn(List.of());
            when(incomeMapper.toResponseList(List.of())).thenReturn(List.of());

            // Act
            List<IncomeResponse> result = incomeService.getIncomesByUser();

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("updateIncome")
    class UpdateIncome {

        @Test
        @DisplayName("Kendi geliri güncellenir; yeni kategori atanır, sahibi değişmez")
        void updateIncome_withOwnIncomeAndCategory_updatesFieldsAndCategory() {
            // Arrange
            Income existing = income(5L, currentUser, ownCategory);
            Category newCategory = category(11L, "Ek gelir", currentUser);
            IncomeRequest request = new IncomeRequest("Prim", "Yıl sonu", 11L, new BigDecimal("2500.00"));
            IncomeResponse expected = response(5L, "Prim", 11L, new BigDecimal("2500.00"));

            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(incomeRepository.findByIdAndUser(5L, currentUser)).thenReturn(Optional.of(existing));
            when(categoryRepository.findByIdAndUser(11L, currentUser)).thenReturn(Optional.of(newCategory));
            when(incomeRepository.save(existing)).thenReturn(existing);
            when(incomeMapper.toResponse(existing)).thenReturn(expected);

            // Act
            IncomeResponse result = incomeService.updateIncome(5L, request);

            // Assert
            assertThat(result).isEqualTo(expected);
            verify(incomeMapper).updateEntity(request, existing);
            assertThat(existing.getCategory()).isSameAs(newCategory);
            assertThat(existing.getUser()).isSameAs(currentUser);
        }

        @Test
        @DisplayName("Başka kullanıcıya ait veya olmayan gelir güncellenemez")
        void updateIncome_whenIncomeNotOwnedByUser_throwsAndDoesNotModify() {
            // Arrange
            IncomeRequest request = new IncomeRequest("Hack", null, 10L, BigDecimal.ONE);
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(incomeRepository.findByIdAndUser(42L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> incomeService.updateIncome(42L, request))
                    .isInstanceOf(IncomeNotFoundException.class);
            verifyNoInteractions(categoryRepository, incomeMapper);
            verify(incomeRepository, never()).save(any());
        }

        @Test
        @DisplayName("Gelir başka kullanıcının kategorisine taşınamaz; kayıt değişmeden kalır")
        void updateIncome_withCategoryNotOwnedByUser_throwsAndLeavesIncomeUnchanged() {
            // Arrange
            Income existing = income(5L, currentUser, ownCategory);
            IncomeRequest request = new IncomeRequest("Prim", null, 77L, BigDecimal.ONE);
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(incomeRepository.findByIdAndUser(5L, currentUser)).thenReturn(Optional.of(existing));
            when(categoryRepository.findByIdAndUser(77L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> incomeService.updateIncome(5L, request))
                    .isInstanceOf(CategoryNotFoundException.class);
            verify(incomeMapper, never()).updateEntity(any(), any());
            verify(incomeRepository, never()).save(any());
            assertThat(existing.getCategory()).isSameAs(ownCategory);
        }
    }

    @Nested
    @DisplayName("deleteIncome")
    class DeleteIncome {

        @Test
        @DisplayName("Kendi geliri silinir")
        void deleteIncome_withOwnIncome_deletesIt() {
            // Arrange
            Income existing = income(5L, currentUser, ownCategory);
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(incomeRepository.findByIdAndUser(5L, currentUser)).thenReturn(Optional.of(existing));

            // Act
            incomeService.deleteIncome(5L);

            // Assert
            verify(incomeRepository).delete(existing);
        }

        @Test
        @DisplayName("Başka kullanıcıya ait veya olmayan gelir silinemez")
        void deleteIncome_whenIncomeNotOwnedByUser_throwsAndDoesNotDelete() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(incomeRepository.findByIdAndUser(42L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> incomeService.deleteIncome(42L))
                    .isInstanceOf(IncomeNotFoundException.class);
            verify(incomeRepository, never()).delete(any());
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

    private static Income income(Long id, User owner, Category category) {
        Income income = new Income();
        income.setId(id);
        income.setTitle("Maaş");
        income.setAmount(BigDecimal.TEN);
        income.setUser(owner);
        income.setCategory(category);
        return income;
    }

    private static IncomeResponse response(Long id, String title, Long categoryId, BigDecimal amount) {
        return new IncomeResponse(id, title, null, categoryId, "kategori", amount, Instant.EPOCH);
    }
}
