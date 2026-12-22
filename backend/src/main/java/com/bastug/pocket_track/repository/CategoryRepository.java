package com.bastug.pocket_track.repository;

import com.bastug.pocket_track.entity.Category;
import com.bastug.pocket_track.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Integer> {
    List<Category> findByUser(User user);

    Optional<Category> findByIdAndUser(int id, User user);
}
