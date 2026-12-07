package org.example.proj.cookbook.repository;

import org.example.proj.cookbook.models.Component;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComponentRepository extends JpaRepository<Component, Long> {
}
