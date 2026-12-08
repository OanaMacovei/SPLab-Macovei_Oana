package org.example.proj.cookbook.repository;

import org.example.proj.cookbook.models.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    List<Recipe> findByParentId(Long parentId);
}
