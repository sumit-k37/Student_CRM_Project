package com.studentcrm.service;

import com.studentcrm.model.FollowUp;
import com.studentcrm.model.Counselor;
import com.studentcrm.model.Lead;
import com.studentcrm.repository.FollowUpRepository;
import com.studentcrm.repository.CounselorRepository;
import com.studentcrm.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FollowUpService {

    @Autowired
    private FollowUpRepository followUpRepository;

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private CounselorRepository counselorRepository;

    @Autowired
    private ActivityLogService activityLogService;

    public FollowUp scheduleFollowUp(Long leadId, Long counselorId, FollowUp followUp, String user) {
        Optional<Lead> leadOpt = leadRepository.findById(leadId);
        Optional<Counselor> counselorOpt = counselorRepository.findById(counselorId);

        if (leadOpt.isPresent() && counselorOpt.isPresent()) {
            followUp.setLead(leadOpt.get());
            followUp.setCounselor(counselorOpt.get());
            followUp.setStatus(FollowUp.FollowUpStatus.PENDING);
            FollowUp savedFollowUp = followUpRepository.save(followUp);
            
            // Log activity
            activityLogService.logActivity(leadOpt.get(), "Follow-up Scheduled", user, 
                "Follow-up scheduled for " + followUp.getScheduledDate());
            
            return savedFollowUp;
        }
        throw new RuntimeException("Lead or Counselor not found");
    }

    public List<FollowUp> getFollowUpsByCounselor(Long counselorId) {
        return followUpRepository.findByCounselor_CounselorIdOrderByScheduledDateAsc(counselorId);
    }

    public List<FollowUp> getPendingFollowUpsByCounselor(Long counselorId) {
        return followUpRepository.findByCounselor_CounselorIdAndStatusOrderByScheduledDateAsc(
            counselorId, FollowUp.FollowUpStatus.PENDING);
    }

    public List<FollowUp> getFollowUpsByLead(Long leadId) {
        return followUpRepository.findByLead_EnquiryIdOrderByScheduledDateAsc(leadId);
    }

    public List<FollowUp> getFollowUpsByDateRange(LocalDateTime start, LocalDateTime end) {
        return followUpRepository.findByScheduledDateBetween(start, end);
    }

    public Optional<FollowUp> getFollowUpById(Long followUpId) {
        return followUpRepository.findById(followUpId);
    }

    public FollowUp updateFollowUp(Long followUpId, FollowUp updatedFollowUp, String user) {
        Optional<FollowUp> existingFollowUp = followUpRepository.findById(followUpId);
        if (existingFollowUp.isPresent()) {
            FollowUp followUp = existingFollowUp.get();
            FollowUp.FollowUpStatus oldStatus = followUp.getStatus();
            
            followUp.setScheduledDate(updatedFollowUp.getScheduledDate());
            followUp.setNotes(updatedFollowUp.getNotes());
            followUp.setType(updatedFollowUp.getType());
            followUp.setStatus(updatedFollowUp.getStatus());
            followUp.setMode(updatedFollowUp.getMode());
            
            if (updatedFollowUp.getStatus() == FollowUp.FollowUpStatus.COMPLETED) {
                followUp.setCompletedDate(LocalDateTime.now());
            }
            
            FollowUp savedFollowUp = followUpRepository.save(followUp);
            
            // Log status change
            if (oldStatus != updatedFollowUp.getStatus()) {
                activityLogService.logActivity(followUp.getLead(), "Follow-up Updated", user, 
                    "Follow-up status changed from " + oldStatus + " to " + updatedFollowUp.getStatus());
            }
            
            return savedFollowUp;
        }
        throw new RuntimeException("Follow-up not found");
    }

    public void deleteFollowUp(Long followUpId, String user) {
        Optional<FollowUp> followUpOpt = followUpRepository.findById(followUpId);
        if (followUpOpt.isPresent()) {
            FollowUp followUp = followUpOpt.get();
            activityLogService.logActivity(followUp.getLead(), "Follow-up Deleted", user, 
                "Follow-up deleted");
            followUpRepository.deleteById(followUpId);
        }
    }

    public FollowUp markAsCompleted(Long followUpId, String user) {
        Optional<FollowUp> followUpOpt = followUpRepository.findById(followUpId);
        if (followUpOpt.isPresent()) {
            FollowUp followUp = followUpOpt.get();
            followUp.setStatus(FollowUp.FollowUpStatus.COMPLETED);
            followUp.setCompletedDate(LocalDateTime.now());
            FollowUp savedFollowUp = followUpRepository.save(followUp);
            
            // Log completion
            activityLogService.logActivity(followUp.getLead(), "Follow-up Completed", user, 
                "Follow-up completed");
            
            return savedFollowUp;
        }
        throw new RuntimeException("Follow-up not found");
    }

    public List<FollowUp> getTodayFollowUpsByCounselor(Long counselorId) {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        return followUpRepository.findByCounselor_CounselorIdAndScheduledDateBetween(
            counselorId, startOfDay, endOfDay);
    }

    public List<FollowUp> getMissedFollowUpsByCounselor(Long counselorId) {
        LocalDateTime now = LocalDateTime.now();
        return followUpRepository.findByCounselor_CounselorIdAndStatusAndScheduledDateBefore(
            counselorId, FollowUp.FollowUpStatus.PENDING, now);
    }

    public List<FollowUp> getUpcomingFollowUpsByCounselor(Long counselorId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        return followUpRepository.findByCounselor_CounselorIdAndStatusAndScheduledDateBetween(
            counselorId, FollowUp.FollowUpStatus.PENDING, now, endOfDay);
    }

    public List<FollowUp> getOverdueFollowUpsByCounselor(Long counselorId) {
        LocalDateTime now = LocalDateTime.now();
        return followUpRepository.findByCounselor_CounselorIdAndStatusAndScheduledDateBefore(
            counselorId, FollowUp.FollowUpStatus.PENDING, now);
    }
}
