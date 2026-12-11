package com.studentcrm.controller;

import com.studentcrm.service.LeadService;
import com.studentcrm.service.CounselorService;
import com.studentcrm.service.LeadsListService;
import com.studentcrm.service.FollowUpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private LeadService leadService;

    @Autowired
    private CounselorService counselorService;

    @Autowired
    private LeadsListService leadsListService;

    @Autowired
    private FollowUpService followUpService;

    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats() {
        try {
            long totalLeads = leadService.getTotalLeadsCount();
            long totalUsers = counselorService.getAllCounselors().size();
            long totalLists = leadsListService.getAllLists().size();

            // Get leads by stage
            long openLeads = leadService.getLeadsCountByStage(com.studentcrm.model.Lead.Stage.Open);
            long cnrLeads = leadService.getLeadsCountByStage(com.studentcrm.model.Lead.Stage.CNR);
            long callBackLeads = leadService.getLeadsCountByStage(com.studentcrm.model.Lead.Stage.Call_Back);
            long stage2Leads = leadService.getLeadsCountByStage(com.studentcrm.model.Lead.Stage.Stage_2);
            long stage25Leads = leadService.getLeadsCountByStage(com.studentcrm.model.Lead.Stage.Stage_2_5);
            long admissionDoneLeads = leadService.getLeadsCountByStage(com.studentcrm.model.Lead.Stage.Admission_done);

            // Get leads by source
            long metaLeads = leadService.getLeadsCountBySource(com.studentcrm.model.Lead.Source.META);
            long websiteLeads = leadService.getLeadsCountBySource(com.studentcrm.model.Lead.Source.WEBSITE);
            long googleLeads = leadService.getLeadsCountBySource(com.studentcrm.model.Lead.Source.GOOGLE);
            long instagramLeads = leadService.getLeadsCountBySource(com.studentcrm.model.Lead.Source.INSTAGRAM);

            // Get leads by status (new pipeline)
            long newLeads = leadService.getLeadsCountByStatus(com.studentcrm.model.Lead.Status.NEW_ENQUIRY);
            long calledLeads = leadService.getLeadsCountByStatus(com.studentcrm.model.Lead.Status.CONTACTED);
            long followUpLeads = leadService.getLeadsCountByStatus(com.studentcrm.model.Lead.Status.FOLLOW_UP);
            long closedLeads = leadService.getLeadsCountByStatus(com.studentcrm.model.Lead.Status.NOT_INTERESTED);
            long convertedLeads = leadService.getLeadsCountByStatus(com.studentcrm.model.Lead.Status.STUDENT_ENROLLED);

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalLeads", totalLeads);
            stats.put("totalUsers", totalUsers);
            stats.put("totalLists", totalLists);

            // Stage breakdown
            Map<String, Long> stageStats = new HashMap<>();
            stageStats.put("open", openLeads);
            stageStats.put("cnr", cnrLeads);
            stageStats.put("callBack", callBackLeads);
            stageStats.put("stage2", stage2Leads);
            stageStats.put("stage25", stage25Leads);
            stageStats.put("admissionDone", admissionDoneLeads);
            stats.put("stageStats", stageStats);

            // Source breakdown
            Map<String, Long> sourceStats = new HashMap<>();
            sourceStats.put("meta", metaLeads);
            sourceStats.put("website", websiteLeads);
            sourceStats.put("google", googleLeads);
            sourceStats.put("instagram", instagramLeads);
            stats.put("sourceStats", sourceStats);

            // Status breakdown
            Map<String, Long> statusStats = new HashMap<>();
            statusStats.put("new", newLeads);
            statusStats.put("called", calledLeads);
            statusStats.put("followUp", followUpLeads);
            statusStats.put("closed", closedLeads);
            statusStats.put("converted", convertedLeads);
            stats.put("statusStats", statusStats);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("stats", stats);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch dashboard stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/counselor/{counselorId}")
    public ResponseEntity<?> getCounselorDashboard(@PathVariable Long counselorId) {
        try {
            LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

            // Today's New Enquiries
            long todayNewEnquiries = leadService.getLeadsByCounselor(counselorId).stream()
                .filter(lead -> lead.getCreatedDate().isAfter(startOfDay) && lead.getCreatedDate().isBefore(endOfDay))
                .count();

            // Today's Follow-ups
            long todayFollowUps = followUpService.getTodayFollowUpsByCounselor(counselorId).size();

            // Missed Follow-ups
            long missedFollowUps = followUpService.getMissedFollowUpsByCounselor(counselorId).size();

            // Admissions Done (leads with ADMISSION_CONFIRMED or FEES_PAID or STUDENT_ENROLLED status)
            long admissionsDone = leadService.getLeadsByCounselor(counselorId).stream()
                .filter(lead -> lead.getStatus() == com.studentcrm.model.Lead.Status.ADMISSION_CONFIRMED ||
                               lead.getStatus() == com.studentcrm.model.Lead.Status.FEES_PAID ||
                               lead.getStatus() == com.studentcrm.model.Lead.Status.STUDENT_ENROLLED)
                .count();

            // Pending Leads (leads with NEW_ENQUIRY, CONTACTED, INTERESTED, DEMO_SCHEDULED, FOLLOW_UP status)
            long pendingLeads = leadService.getLeadsByCounselor(counselorId).stream()
                .filter(lead -> lead.getStatus() == com.studentcrm.model.Lead.Status.NEW_ENQUIRY ||
                               lead.getStatus() == com.studentcrm.model.Lead.Status.CONTACTED ||
                               lead.getStatus() == com.studentcrm.model.Lead.Status.INTERESTED ||
                               lead.getStatus() == com.studentcrm.model.Lead.Status.DEMO_SCHEDULED ||
                               lead.getStatus() == com.studentcrm.model.Lead.Status.FOLLOW_UP)
                .count();

            // Total Calls Made (completed follow-ups)
            long totalCallsMade = followUpService.getFollowUpsByCounselor(counselorId).stream()
                .filter(followUp -> followUp.getStatus() == com.studentcrm.model.FollowUp.FollowUpStatus.COMPLETED)
                .count();

            Map<String, Object> stats = new HashMap<>();
            stats.put("todayNewEnquiries", todayNewEnquiries);
            stats.put("todayFollowUps", todayFollowUps);
            stats.put("missedFollowUps", missedFollowUps);
            stats.put("admissionsDone", admissionsDone);
            stats.put("pendingLeads", pendingLeads);
            stats.put("totalCallsMade", totalCallsMade);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("stats", stats);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch counselor dashboard: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
