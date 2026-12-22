package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.income.IncomeRequest;
import com.bastug.pocket_track.dto.income.IncomeResponse;
import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.Income;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.exception.CategoryNotFoundException;
import com.bastug.pocket_track.exception.IncomeNotFoundException;
import com.bastug.pocket_track.mapper.IncomeMapper;
import com.bastug.pocket_track.repository.CategoryRepository;
import com.bastug.pocket_track.repository.IncomeRepository;
import com.bastug.pocket_track.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IncomeService {
    private final IncomeMapper incomeMapper;
    private final IncomeRepository incomeRepository;
    private final CurrentUserService currentUserService;
    private final CategoryRepository categoryRepository;

    @Transactional
    public IncomeResponse createIncome(IncomeRequest incomeRequest) {
        User user = currentUserService.findCurrentUser();
        Category category = findOwnedCategory(incomeRequest.categoryId(), user);

        Income income = incomeMapper.toEntity(incomeRequest);
        income.setUser(user);
        income.setCategory(category);
        return incomeMapper.toResponse(incomeRepository.save(income));
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getIncomesByUser() {
        User user = currentUserService.findCurrentUser();
        return incomeMapper.toResponseList(incomeRepository.findByUserOrderByCreatedAtDesc(user));
    }

    @Transactional
    public IncomeResponse updateIncome(Long id, IncomeRequest incomeRequest) {
        User user = currentUserService.findCurrentUser();
        Income income = findOwnedIncome(id, user);
        Category category = findOwnedCategory(incomeRequest.categoryId(), user);

        incomeMapper.updateEntity(incomeRequest, income);
        income.setCategory(category);
        return incomeMapper.toResponse(incomeRepository.save(income));
    }

    @Transactional
    public void deleteIncome(Long id) {
        User user = currentUserService.findCurrentUser();
        incomeRepository.delete(findOwnedIncome(id, user));
    }

    private Income findOwnedIncome(Long id, User user) {
        return incomeRepository.findByIdAndUser(id, user).orElseThrow(IncomeNotFoundException::new);
    }

    private Category findOwnedCategory(Long categoryId, User user) {
        return categoryRepository.findByIdAndUser(categoryId, user).orElseThrow(CategoryNotFoundException::new);
    }
}
