package com.bastug.pocket_track.repository;

import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.Expense;
import com.bastug.pocket_track.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    @EntityGraph(attributePaths = "category")
    List<Expense> findByUserOrderByCreatedAtDesc(User user);

    boolean existsByCategory(Category category);
}
