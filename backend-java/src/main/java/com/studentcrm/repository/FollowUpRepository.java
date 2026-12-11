package com.studentcrm.repository;

import com.studentcrm.model.FollowUp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {
    List<FollowUp> findByCounselor_CounselorIdOrderByScheduledDateAsc(Long counselorId);
    List<FollowUp> findByLead_EnquiryIdOrderByScheduledDateAsc(Long leadId);
    List<FollowUp> findByCounselor_CounselorIdAndStatusOrderByScheduledDateAsc(Long counselorId, FollowUp.FollowUpStatus status);
    List<FollowUp> findByScheduledDateBetween(LocalDateTime start, LocalDateTime end);
    List<FollowUp> findByCounselor_CounselorIdAndScheduledDateBetween(Long counselorId, LocalDateTime start, LocalDateTime end);
    List<FollowUp> findByCounselor_CounselorIdAndStatusAndScheduledDateBefore(Long counselorId, FollowUp.FollowUpStatus status, LocalDateTime date);
    List<FollowUp> findByCounselor_CounselorIdAndStatusAndScheduledDateBetween(Long counselorId, FollowUp.FollowUpStatus status, LocalDateTime start, LocalDateTime end);
}
