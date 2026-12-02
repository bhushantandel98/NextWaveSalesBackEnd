package com.smashcourt.pos.repository;

import com.smashcourt.pos.entity.PlayerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PlayerRepository extends JpaRepository<PlayerEntity, UUID> {
    List<PlayerEntity> findAllByOrderByNameAsc();
    List<PlayerEntity> findByActiveTrueOrderByNameAsc();
    boolean existsByNameIgnoreCase(String name);
}
