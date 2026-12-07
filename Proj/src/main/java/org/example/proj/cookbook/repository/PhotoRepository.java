package org.example.proj.cookbook.repository;

import org.example.proj.cookbook.models.Photo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhotoRepository extends JpaRepository<Photo, Long> {
}
