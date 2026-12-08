package org.example.proj.cookbook.repository;

import org.example.proj.cookbook.AbstractNode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NodeRepository extends JpaRepository<AbstractNode, Long> {
}
