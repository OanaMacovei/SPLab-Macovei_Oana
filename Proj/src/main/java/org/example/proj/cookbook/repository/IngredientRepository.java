package org.example.proj.cookbook.repository;

import org.example.proj.cookbook.models.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
}
