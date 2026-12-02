package com.smashcourt.pos.repository;

import com.smashcourt.pos.entity.ApprovalRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequestEntity, UUID> {
    List<ApprovalRequestEntity> findAllByOrderByRequestedAtDesc();
}
