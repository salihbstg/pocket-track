package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.category.CategoryResponse;
import com.bastug.pocket_track.dto.category.CreateCategoryRequest;
import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.CategoryInUseException;
import com.bastug.pocket_track.exception.CategoryNotFoundException;
import com.bastug.pocket_track.mapper.CategoryMapper;
import com.bastug.pocket_track.repository.CategoryRepository;
import com.bastug.pocket_track.repository.ExpenseRepository;
import com.bastug.pocket_track.repository.IncomeRepository;
import com.bastug.pocket_track.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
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

    public CategoryResponse getCategoryById(Long id) {
        return categoryMapper.toResponse(findOwnedCategory(id));
    }

    public CategoryResponse updateCategory(Long id, CreateCategoryRequest request) {
        Category category = findOwnedCategory(id);
        category.setName(request.name());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    public void deleteById(Long id) {
        Category category = findOwnedCategory(id);
        if (expenseRepository.existsByCategory(category) || incomeRepository.existsByCategory(category)) {
            throw new CategoryInUseException();
        }
        categoryRepository.delete(category);
    }

    private Category findOwnedCategory(Long id) {
        User user = currentUserService.findCurrentUser();
        return categoryRepository.findByIdAndUser(id, user).orElseThrow(CategoryNotFoundException::new);
    }
}
