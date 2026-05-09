package com.fsad.equipment.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.fsad.equipment.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
