package com.studentcrm.repository;

import com.studentcrm.model.Counselor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CounselorRepository extends JpaRepository<Counselor, Long> {
    Optional<Counselor> findByUsername(String username);
    Optional<Counselor> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
