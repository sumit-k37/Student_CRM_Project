package com.studentcrm.repository;

import com.studentcrm.model.Admission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdmissionRepository extends JpaRepository<Admission, Long> {
    Optional<Admission> findByLead_EnquiryId(Long leadId);
    List<Admission> findByCounselor_CounselorId(Long counselorId);
    List<Admission> findByTrainer_CounselorId(Long trainerId);
    List<Admission> findByStatus(Admission.AdmissionStatus status);
    long countByAdmissionDateBetween(LocalDateTime start, LocalDateTime end);
}
