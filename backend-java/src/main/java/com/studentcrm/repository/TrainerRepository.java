package com.studentcrm.repository;

import com.studentcrm.model.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainerRepository extends JpaRepository<Trainer, Long> {
    Optional<Trainer> findByUsername(String username);
    Optional<Trainer> findByEmail(String email);
    List<Trainer> findByStatus(String status);
    List<Trainer> findByRole(String role);
}
