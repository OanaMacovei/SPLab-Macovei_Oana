package org.example.proj.cookbook.repository;

import org.example.proj.cookbook.models.Instruction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstructionRepository extends JpaRepository<Instruction, Long> {
}
