package org.example.proj.cookbook.repository;

import org.example.proj.cookbook.models.Cookbook;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CookbookRepository extends JpaRepository<Cookbook, Long> {

}
