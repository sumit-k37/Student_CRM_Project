package com.studentcrm.service;

import com.studentcrm.model.ActivityLog;
import com.studentcrm.model.Lead;
import com.studentcrm.repository.ActivityLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityLogService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    public ActivityLog logActivity(Lead lead, String action, String user, String details) {
        ActivityLog log = new ActivityLog(lead, action, user, details);
        return activityLogRepository.save(log);
    }

    public List<ActivityLog> getActivitiesByLead(Long leadId) {
        return activityLogRepository.findByLead_EnquiryIdOrderByTimestampDesc(leadId);
    }

    public List<ActivityLog> getActivitiesByUser(String user) {
        return activityLogRepository.findByUserOrderByTimestampDesc(user);
    }

    public List<ActivityLog> getActivitiesByDateRange(LocalDateTime start, LocalDateTime end) {
        return activityLogRepository.findByTimestampBetweenOrderByTimestampDesc(start, end);
    }

    public List<ActivityLog> searchByAction(String action) {
        return activityLogRepository.findByActionContainingIgnoreCase(action);
    }
}
