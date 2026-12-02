package com.smashcourt.pos.repository;

import com.smashcourt.pos.entity.DayClosingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DayClosingRepository extends JpaRepository<DayClosingEntity, UUID> {
    List<DayClosingEntity> findAllByOrderByCreatedAtDesc();
}
