package com.bastug.pocket_track.repository;

import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.Expense;
import com.bastug.pocket_track.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    @EntityGraph(attributePaths = "category")
    List<Expense> findByUserOrderByCreatedAtDesc(User user);

    @EntityGraph(attributePaths = "category")
    Optional<Expense> findByIdAndUser(Long id, User user);

    boolean existsByCategory(Category category);

    @Query("select coalesce(sum(e.amount), 0) from Expense e where e.user = :user")
    BigDecimal sumAmountByUser(@Param("user") User user);
}
