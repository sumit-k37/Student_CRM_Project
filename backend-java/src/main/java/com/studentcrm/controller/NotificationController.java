package com.studentcrm.controller;

import com.studentcrm.service.FollowUpService;
import com.studentcrm.service.LeadService;
import com.studentcrm.service.ActivityLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private FollowUpService followUpService;

    @Autowired
    private LeadService leadService;

    @Autowired
    private ActivityLogService activityLogService;

    @GetMapping("/counselor/{counselorId}")
    public ResponseEntity<?> getCounselorNotifications(@PathVariable Long counselorId) {
        try {
            List<Map<String, Object>> notifications = new ArrayList<>();
            LocalDateTime now = LocalDateTime.now();

            // Upcoming follow-ups (next 1 hour)
            LocalDateTime oneHourLater = now.plusHours(1);
            List<com.studentcrm.model.FollowUp> upcomingFollowUps = 
                followUpService.getFollowUpsByCounselor(counselorId).stream()
                    .filter(f -> f.getStatus() == com.studentcrm.model.FollowUp.FollowUpStatus.PENDING)
                    .filter(f -> f.getScheduledDate().isAfter(now) && f.getScheduledDate().isBefore(oneHourLater))
                    .toList();

            for (com.studentcrm.model.FollowUp followUp : upcomingFollowUps) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("type", "UPCOMING_FOLLOW_UP");
                notification.put("message", "Reminder: Call " + followUp.getLead().getStudentName() + 
                    " at " + followUp.getScheduledDate() + " regarding " + followUp.getLead().getCourse());
                notification.put("leadId", followUp.getLead().getEnquiryId());
                notification.put("followUpId", followUp.getFollowUpId());
                notification.put("scheduledTime", followUp.getScheduledDate());
                notifications.add(notification);
            }

            // Overdue follow-ups
            List<com.studentcrm.model.FollowUp> overdueFollowUps = 
                followUpService.getOverdueFollowUpsByCounselor(counselorId);

            for (com.studentcrm.model.FollowUp followUp : overdueFollowUps) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("type", "OVERDUE_FOLLOW_UP");
                notification.put("message", "Overdue: Follow-up with " + followUp.getLead().getStudentName() + 
                    " was scheduled for " + followUp.getScheduledDate());
                notification.put("leadId", followUp.getLead().getEnquiryId());
                notification.put("followUpId", followUp.getFollowUpId());
                notification.put("scheduledTime", followUp.getScheduledDate());
                notifications.add(notification);
            }

            // Demo reminders (leads with DEMO_SCHEDULED status)
            List<com.studentcrm.model.Lead> demoLeads = leadService.getLeadsByCounselor(counselorId).stream()
                .filter(l -> l.getStatus() == com.studentcrm.model.Lead.Status.DEMO_SCHEDULED)
                .toList();

            for (com.studentcrm.model.Lead lead : demoLeads) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("type", "DEMO_REMINDER");
                notification.put("message", "Demo scheduled for " + lead.getStudentName() + 
                    " for course " + lead.getCourse());
                notification.put("leadId", lead.getEnquiryId());
                notifications.add(notification);
            }

            // Document pending reminders (leads with ADMISSION_CONFIRMED status but not FEES_PAID)
            List<com.studentcrm.model.Lead> documentPendingLeads = leadService.getLeadsByCounselor(counselorId).stream()
                .filter(l -> l.getStatus() == com.studentcrm.model.Lead.Status.ADMISSION_CONFIRMED)
                .toList();

            for (com.studentcrm.model.Lead lead : documentPendingLeads) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("type", "DOCUMENT_PENDING");
                notification.put("message", "Document pending for " + lead.getStudentName() + 
                    " - Admission confirmed, awaiting fee payment");
                notification.put("leadId", lead.getEnquiryId());
                notifications.add(notification);
            }

            // Fee payment reminders (leads with FEES_PAID status but not STUDENT_ENROLLED)
            List<com.studentcrm.model.Lead> feePendingLeads = leadService.getLeadsByCounselor(counselorId).stream()
                .filter(l -> l.getStatus() == com.studentcrm.model.Lead.Status.FEES_PAID)
                .toList();

            for (com.studentcrm.model.Lead lead : feePendingLeads) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("type", "FEE_PAYMENT_REMINDER");
                notification.put("message", "Fee payment pending for " + lead.getStudentName() + 
                    " - Complete enrollment process");
                notification.put("leadId", lead.getEnquiryId());
                notifications.add(notification);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("notifications", notifications);
            response.put("count", notifications.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
