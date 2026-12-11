package com.studentcrm.repository;

import com.studentcrm.model.ActivityLog;
import com.studentcrm.model.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findByLead_EnquiryIdOrderByTimestampDesc(Long leadId);

    List<ActivityLog> findByUserOrderByTimestampDesc(String user);

    List<ActivityLog> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime start, LocalDateTime end);

    List<ActivityLog> findByActionContainingIgnoreCase(String action);
}
