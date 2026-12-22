package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.category.CategoryResponse;
import com.bastug.pocket_track.dto.category.CreateCategoryRequest;
import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.CategoryInUseException;
import com.bastug.pocket_track.exception.CategoryNotFoundException;
import com.bastug.pocket_track.exception.InvalidCredentialsException;
import com.bastug.pocket_track.mapper.CategoryMapper;
import com.bastug.pocket_track.repository.CategoryRepository;
import com.bastug.pocket_track.repository.ExpenseRepository;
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
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private CategoryMapper categoryMapper;
    @Mock
    private ExpenseRepository expenseRepository;
    @Mock
    private IncomeRepository incomeRepository;
    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private CategoryService categoryService;

    private User currentUser;
    private Category ownCategory;

    @BeforeEach
    void setUp() {
        currentUser = new User();
        currentUser.setId(1L);
        currentUser.setUsername("alice");

        ownCategory = new Category();
        ownCategory.setId(10L);
        ownCategory.setName("Market");
        ownCategory.setUser(currentUser);
    }

    @Nested
    @DisplayName("createCategory")
    class CreateCategory {

        @Test
        @DisplayName("Kategori, istekteki adla ve mevcut kullanıcıya ait olarak kaydedilir")
        void createCategory_savesCategoryWithNameAndCurrentUser() {
            // Arrange
            CategoryResponse expected = new CategoryResponse(10L, "Ulaşım");
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));
            when(categoryMapper.toResponse(any(Category.class))).thenReturn(expected);

            // Act
            CategoryResponse result = categoryService.createCategory(new CreateCategoryRequest("Ulaşım"));

            // Assert
            assertThat(result).isEqualTo(expected);
            ArgumentCaptor<Category> saved = ArgumentCaptor.forClass(Category.class);
            verify(categoryRepository).save(saved.capture());
            assertThat(saved.getValue().getName()).isEqualTo("Ulaşım");
            assertThat(saved.getValue().getUser()).isSameAs(currentUser);
            assertThat(saved.getValue().getId()).isNull();
        }

        @Test
        @DisplayName("Kimliği doğrulanmamış istekte kategori kaydedilmez")
        void createCategory_whenUnauthenticated_propagatesAndDoesNotSave() {
            // Arrange
            when(currentUserService.findCurrentUser())
                    .thenThrow(new InvalidCredentialsException("Kimlik doğrulaması gerekli."));

            // Act & Assert
            assertThatThrownBy(() -> categoryService.createCategory(new CreateCategoryRequest("Market")))
                    .isInstanceOf(InvalidCredentialsException.class);
            verifyNoInteractions(categoryRepository);
        }
    }

    @Nested
    @DisplayName("getAllCategories")
    class GetAllCategories {

        @Test
        @DisplayName("Yalnızca mevcut kullanıcının kategorileri listelenir")
        void getAllCategories_returnsOnlyCurrentUsersCategories() {
            // Arrange
            List<Category> categories = List.of(ownCategory);
            List<CategoryResponse> expected = List.of(new CategoryResponse(10L, "Market"));
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByUser(currentUser)).thenReturn(categories);
            when(categoryMapper.toResponseList(categories)).thenReturn(expected);

            // Act
            List<CategoryResponse> result = categoryService.getAllCategories();

            // Assert
            assertThat(result).containsExactlyElementsOf(expected);
        }

        @Test
        @DisplayName("Hiç kategorisi olmayan kullanıcıya boş liste döner")
        void getAllCategories_whenNoCategories_returnsEmptyList() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByUser(currentUser)).thenReturn(List.of());
            when(categoryMapper.toResponseList(List.of())).thenReturn(List.of());

            // Act
            List<CategoryResponse> result = categoryService.getAllCategories();

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getCategoryById")
    class GetCategoryById {

        @Test
        @DisplayName("Kullanıcının kendi kategorisi döner")
        void getCategoryById_withOwnCategory_returnsIt() {
            // Arrange
            CategoryResponse expected = new CategoryResponse(10L, "Market");
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(10L, currentUser)).thenReturn(Optional.of(ownCategory));
            when(categoryMapper.toResponse(ownCategory)).thenReturn(expected);

            // Act
            CategoryResponse result = categoryService.getCategoryById(10L);

            // Assert
            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("Başka kullanıcıya ait veya olmayan kategori bulunamadı hatası verir")
        void getCategoryById_whenNotOwnedByUser_throwsCategoryNotFound() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(99L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> categoryService.getCategoryById(99L))
                    .isInstanceOf(CategoryNotFoundException.class);
            verifyNoInteractions(categoryMapper);
        }
    }

    @Nested
    @DisplayName("updateCategory")
    class UpdateCategory {

        @Test
        @DisplayName("Kendi kategorisinin adı güncellenir, sahibi değişmez")
        void updateCategory_withOwnCategory_updatesNameAndKeepsOwner() {
            // Arrange
            CategoryResponse expected = new CategoryResponse(10L, "Süpermarket");
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(10L, currentUser)).thenReturn(Optional.of(ownCategory));
            when(categoryRepository.save(ownCategory)).thenReturn(ownCategory);
            when(categoryMapper.toResponse(ownCategory)).thenReturn(expected);

            // Act
            CategoryResponse result = categoryService.updateCategory(10L, new CreateCategoryRequest("Süpermarket"));

            // Assert
            assertThat(result).isEqualTo(expected);
            assertThat(ownCategory.getName()).isEqualTo("Süpermarket");
            assertThat(ownCategory.getUser()).isSameAs(currentUser);
        }

        @Test
        @DisplayName("Başka kullanıcıya ait veya olmayan kategori güncellenemez")
        void updateCategory_whenNotOwnedByUser_throwsAndDoesNotSave() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(99L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> categoryService.updateCategory(99L, new CreateCategoryRequest("Hack")))
                    .isInstanceOf(CategoryNotFoundException.class);
            verify(categoryRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("deleteById")
    class DeleteById {

        @Test
        @DisplayName("Hiçbir gelir veya giderde kullanılmayan kendi kategorisi silinir")
        void deleteById_whenCategoryUnused_deletesIt() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(10L, currentUser)).thenReturn(Optional.of(ownCategory));
            when(expenseRepository.existsByCategory(ownCategory)).thenReturn(false);
            when(incomeRepository.existsByCategory(ownCategory)).thenReturn(false);

            // Act
            categoryService.deleteById(10L);

            // Assert
            verify(categoryRepository).delete(ownCategory);
        }

        @Test
        @DisplayName("Giderlerde kullanılan kategori silinemez")
        void deleteById_whenUsedByExpense_throwsCategoryInUse() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(10L, currentUser)).thenReturn(Optional.of(ownCategory));
            when(expenseRepository.existsByCategory(ownCategory)).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> categoryService.deleteById(10L))
                    .isInstanceOf(CategoryInUseException.class);
            verify(categoryRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Yalnızca gelirlerde kullanılan kategori de silinemez")
        void deleteById_whenUsedOnlyByIncome_throwsCategoryInUse() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(10L, currentUser)).thenReturn(Optional.of(ownCategory));
            when(expenseRepository.existsByCategory(ownCategory)).thenReturn(false);
            when(incomeRepository.existsByCategory(ownCategory)).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> categoryService.deleteById(10L))
                    .isInstanceOf(CategoryInUseException.class);
            verify(categoryRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Başka kullanıcıya ait veya olmayan kategori silinemez; kullanım kontrolü bile yapılmaz")
        void deleteById_whenNotOwnedByUser_throwsAndDoesNotDelete() {
            // Arrange
            when(currentUserService.findCurrentUser()).thenReturn(currentUser);
            when(categoryRepository.findByIdAndUser(99L, currentUser)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> categoryService.deleteById(99L))
                    .isInstanceOf(CategoryNotFoundException.class);
            verifyNoInteractions(expenseRepository, incomeRepository);
            verify(categoryRepository, never()).delete(any());
        }
    }
}
