package com.smashcourt.pos.repository;

import com.smashcourt.pos.entity.SlotBookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SlotBookingRepository extends JpaRepository<SlotBookingEntity, UUID> {
    List<SlotBookingEntity> findAllByOrderByBookingDateDescCreatedAtDesc();
    List<SlotBookingEntity> findByBookingDateOrderByCreatedAtDesc(LocalDate bookingDate);
}
