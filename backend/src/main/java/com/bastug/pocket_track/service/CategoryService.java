package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.category.CategoryResponse;
import com.bastug.pocket_track.dto.category.CreateCategoryRequest;
import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.CategoryNotFoundException;
import com.bastug.pocket_track.mapper.CategoryMapper;
import com.bastug.pocket_track.repository.CategoryRepository;
import com.bastug.pocket_track.repository.ExpenseRepository;
import com.bastug.pocket_track.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ExpenseRepository expenseRepository;
    private final CurrentUserService currentUserService;

    public CategoryResponse createCategory(CreateCategoryRequest createCategoryRequest) {
        Category category = new Category();
        category.setName(createCategoryRequest.name());
        category.setUser(currentUserService.findCurrentUser());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    public List<CategoryResponse> getAllCategories() {
        User user = currentUserService.findCurrentUser();
        return categoryMapper.toResponseList(categoryRepository.findByUser(user));
    }

    public CategoryResponse getCategoryById(int id) {
        return categoryMapper.toResponse(findOwnedCategory(id));
    }

    public CategoryResponse updateCategory(int id, CreateCategoryRequest request) {
        Category category = findOwnedCategory(id);
        category.setName(request.name());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    public void deleteById(int id) {
        Category category = findOwnedCategory(id);
        if (expenseRepository.existsByCategory(category)) {
            // Harcamalar kategoriye bağlı (NOT NULL FK); kullanılmış kategori silinmez, veri bütünlüğü korunur.
            throw new DataIntegrityViolationException("Bu kategori harcamalarda kullanıldığı için silinemez.");
        }
        categoryRepository.delete(category);
    }

    // Kategori yoksa veya başka kullanıcıya aitse aynı hata döner: varlığı sızdırılmaz.
    private Category findOwnedCategory(int id) {
        User user = currentUserService.findCurrentUser();
        return categoryRepository.findByIdAndUser(id, user).orElseThrow(CategoryNotFoundException::new);
    }
}
