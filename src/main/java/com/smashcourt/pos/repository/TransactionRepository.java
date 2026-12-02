package com.smashcourt.pos.repository;

import com.smashcourt.pos.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<TransactionEntity, UUID> {
    List<TransactionEntity> findAllByOrderByCreatedAtDesc();
    List<TransactionEntity> findBySubmittedByOrderByCreatedAtDesc(String submittedBy);
}
