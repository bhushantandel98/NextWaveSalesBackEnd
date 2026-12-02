package com.smashcourt.pos.repository;

import com.smashcourt.pos.entity.CardStatus;
import com.smashcourt.pos.entity.CustomerCardEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface CustomerCardRepository extends JpaRepository<CustomerCardEntity, UUID> {
    List<CustomerCardEntity> findByStatusOrderByUpdatedAtDesc(CardStatus status);
}
