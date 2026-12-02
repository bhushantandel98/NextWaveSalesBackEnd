package com.smashcourt.pos.repository;

import com.smashcourt.pos.entity.AppUserEntity;
import com.smashcourt.pos.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUserEntity, UUID> {
    Optional<AppUserEntity> findByEmailIgnoreCaseOrEmployeeCodeIgnoreCase(String email, String employeeCode);
    Optional<AppUserEntity> findFirstByRoleAndActiveTrue(UserRole role);
}
