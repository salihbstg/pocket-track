package com.bastug.pocket_track.repository;

import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.Income;
import com.bastug.pocket_track.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IncomeRepository extends JpaRepository<Income, Long> {
    @EntityGraph(attributePaths = "category")
    List<Income> findByUserOrderByCreatedAtDesc(User user);

    @EntityGraph(attributePaths = "category")
    Optional<Income> findByIdAndUser(Long id, User user);

    boolean existsByCategory(Category category);

    @Query("select coalesce(sum(i.amount), 0) from Income i where i.user = :user")
    BigDecimal sumAmountByUser(@Param("user") User user);
}
