package org.example.proj.cookbook.repository;

import org.example.proj.cookbook.models.Timer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimerRepository extends JpaRepository<Timer, Long> {
}
