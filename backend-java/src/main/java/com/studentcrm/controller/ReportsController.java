package com.studentcrm.controller;

import com.studentcrm.model.Lead;
import com.studentcrm.model.Admission;
import com.studentcrm.model.Counselor;
import com.studentcrm.service.LeadService;
import com.studentcrm.service.AdmissionService;
import com.studentcrm.service.CounselorService;
import com.studentcrm.service.FollowUpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportsController {

    @Autowired
    private LeadService leadService;

    @Autowired
    private AdmissionService admissionService;

    @Autowired
    private CounselorService counselorService;

    @Autowired
    private FollowUpService followUpService;

    @GetMapping("/overview")
    public ResponseEntity<?> getOverviewStats() {
        try {
            Map<String, Object> stats = new HashMap<>();

            // Total enquiries
            long totalEnquiries = leadService.getTotalLeadsCount();
            stats.put("totalEnquiries", totalEnquiries);

            // Total admissions
            long totalAdmissions = admissionService.getTotalAdmissionsCount();
            stats.put("totalAdmissions", totalAdmissions);

            // Total counselors
            long totalCounselors = counselorService.getAllCounselors().size();
            stats.put("totalCounselors", totalCounselors);

            // Conversion rate
            double conversionRate = totalEnquiries > 0 ? 
                (double) totalAdmissions / totalEnquiries * 100 : 0;
            stats.put("conversionRate", Math.round(conversionRate * 100.0) / 100.0);

            // Breakdown by lead status (new pipeline)
            Map<String, Long> statusStats = new HashMap<>();
            statusStats.put("new_enquiry", leadService.getLeadsCountByStatus(Lead.Status.NEW_ENQUIRY));
            statusStats.put("contacted", leadService.getLeadsCountByStatus(Lead.Status.CONTACTED));
            statusStats.put("interested", leadService.getLeadsCountByStatus(Lead.Status.INTERESTED));
            statusStats.put("demo_scheduled", leadService.getLeadsCountByStatus(Lead.Status.DEMO_SCHEDULED));
            statusStats.put("follow_up", leadService.getLeadsCountByStatus(Lead.Status.FOLLOW_UP));
            statusStats.put("admission_confirmed", leadService.getLeadsCountByStatus(Lead.Status.ADMISSION_CONFIRMED));
            statusStats.put("fees_paid", leadService.getLeadsCountByStatus(Lead.Status.FEES_PAID));
            statusStats.put("student_enrolled", leadService.getLeadsCountByStatus(Lead.Status.STUDENT_ENROLLED));
            statusStats.put("not_interested", leadService.getLeadsCountByStatus(Lead.Status.NOT_INTERESTED));
            statusStats.put("lost", leadService.getLeadsCountByStatus(Lead.Status.LOST));
            stats.put("statusStats", statusStats);

            // Breakdown by lead source
            Map<String, Long> sourceStats = new HashMap<>();
            sourceStats.put("meta", leadService.getLeadsCountBySource(Lead.Source.META));
            sourceStats.put("website", leadService.getLeadsCountBySource(Lead.Source.WEBSITE));
            sourceStats.put("google", leadService.getLeadsCountBySource(Lead.Source.GOOGLE));
            sourceStats.put("instagram", leadService.getLeadsCountBySource(Lead.Source.INSTAGRAM));
            stats.put("sourceStats", sourceStats);

            // Pending follow-ups
            long pendingFollowUps = 0;
            for (Counselor counselor : counselorService.getAllCounselors()) {
                pendingFollowUps += followUpService.getPendingFollowUpsByCounselor(counselor.getCounselorId()).size();
            }
            stats.put("pendingFollowUps", pendingFollowUps);

            // Lost leads
            long lostLeads = leadService.getLeadsCountByStatus(Lead.Status.LOST) + 
                           leadService.getLeadsCountByStatus(Lead.Status.NOT_INTERESTED);
            stats.put("lostLeads", lostLeads);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("stats", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    @GetMapping("/daily")
    public ResponseEntity<?> getDailyReport() {
        try {
            LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

            Map<String, Object> report = new HashMap<>();

            // Today's enquiries
            List<Lead> todayLeads = leadService.getLeadsByDateRange(startOfDay, endOfDay);
            report.put("todayEnquiries", todayLeads.size());

            // Today's admissions
            List<Admission> allAdmissions = admissionService.getAllAdmissions();
            long todayAdmissions = allAdmissions.stream()
                .filter(admission -> admission.getAdmissionDate().isAfter(startOfDay) && 
                                     admission.getAdmissionDate().isBefore(endOfDay))
                .count();
            report.put("todayAdmissions", todayAdmissions);

            // Conversion percentage today
            double todayConversionRate = todayLeads.size() > 0 ? 
                (double) todayAdmissions / todayLeads.size() * 100 : 0;
            report.put("todayConversionRate", Math.round(todayConversionRate * 100.0) / 100.0);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("report", report);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    @GetMapping("/counselor-performance")
    public ResponseEntity<?> getCounselorPerformance() {
        try {
            List<Counselor> counselors = counselorService.getAllCounselors();
            List<Map<String, Object>> performanceData = new java.util.ArrayList<>();

            for (Counselor counselor : counselors) {
                Map<String, Object> counselorData = new HashMap<>();
                counselorData.put("counselorId", counselor.getCounselorId());
                counselorData.put("name", counselor.getName());
                counselorData.put("email", counselor.getEmail());
                counselorData.put("assignedLeadsCount", counselor.getAssignedLeadsCount());

                // Get leads assigned to this counselor
                List<Lead> assignedLeads = leadService.getLeadsByCounselor(counselor.getCounselorId());
                counselorData.put("totalAssignedLeads", assignedLeads.size());

                // Count converted leads (new pipeline)
                long convertedLeads = assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.STUDENT_ENROLLED)
                    .count();
                counselorData.put("convertedLeads", convertedLeads);

                // Count leads in each status (new pipeline)
                Map<String, Long> statusBreakdown = new HashMap<>();
                statusBreakdown.put("new_enquiry", assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.NEW_ENQUIRY).count());
                statusBreakdown.put("contacted", assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.CONTACTED).count());
                statusBreakdown.put("interested", assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.INTERESTED).count());
                statusBreakdown.put("demo_scheduled", assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.DEMO_SCHEDULED).count());
                statusBreakdown.put("follow_up", assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.FOLLOW_UP).count());
                statusBreakdown.put("admission_confirmed", assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.ADMISSION_CONFIRMED).count());
                statusBreakdown.put("fees_paid", assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.FEES_PAID).count());
                statusBreakdown.put("student_enrolled", assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.STUDENT_ENROLLED).count());
                statusBreakdown.put("not_interested", assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.NOT_INTERESTED).count());
                statusBreakdown.put("lost", assignedLeads.stream()
                    .filter(lead -> lead.getStatus() == Lead.Status.LOST).count());
                counselorData.put("statusBreakdown", statusBreakdown);

                // Calculate conversion rate
                double conversionRate = assignedLeads.size() > 0 ? 
                    (double) convertedLeads / assignedLeads.size() * 100 : 0;
                counselorData.put("conversionRate", Math.round(conversionRate * 100.0) / 100.0);

                // Pending follow-ups for this counselor
                long pendingFollowUps = followUpService.getPendingFollowUpsByCounselor(counselor.getCounselorId()).size();
                counselorData.put("pendingFollowUps", pendingFollowUps);

                performanceData.add(counselorData);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("performanceData", performanceData);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    @GetMapping("/course-wise")
    public ResponseEntity<?> getCourseWiseReport() {
        try {
            List<Lead> allLeads = leadService.getAllLeads();
            Map<String, Map<String, Object>> courseData = new HashMap<>();

            for (Lead lead : allLeads) {
                String course = lead.getCourse() != null ? lead.getCourse() : "Unknown";
                
                if (!courseData.containsKey(course)) {
                    Map<String, Object> data = new HashMap<>();
                    data.put("totalLeads", 0L);
                    data.put("convertedLeads", 0L);
                    data.put("pendingLeads", 0L);
                    courseData.put(course, data);
                }

                Map<String, Object> data = courseData.get(course);
                data.put("totalLeads", (Long) data.get("totalLeads") + 1);

                if (lead.getStatus() == Lead.Status.STUDENT_ENROLLED) {
                    data.put("convertedLeads", (Long) data.get("convertedLeads") + 1);
                } else if (lead.getStatus() == Lead.Status.NEW_ENQUIRY || 
                           lead.getStatus() == Lead.Status.CONTACTED ||
                           lead.getStatus() == Lead.Status.INTERESTED ||
                           lead.getStatus() == Lead.Status.DEMO_SCHEDULED ||
                           lead.getStatus() == Lead.Status.FOLLOW_UP) {
                    data.put("pendingLeads", (Long) data.get("pendingLeads") + 1);
                }
            }

            // Calculate conversion rates
            for (Map<String, Object> data : courseData.values()) {
                long total = (Long) data.get("totalLeads");
                long converted = (Long) data.get("convertedLeads");
                double conversionRate = total > 0 ? (double) converted / total * 100 : 0;
                data.put("conversionRate", Math.round(conversionRate * 100.0) / 100.0);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("courseData", courseData);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    @GetMapping("/admissions")
    public ResponseEntity<?> getAdmissionsReport() {
        try {
            List<Admission> admissions = admissionService.getAllAdmissions();
            
            Map<String, Object> report = new HashMap<>();
            report.put("totalAdmissions", admissions.size());
            
            // Breakdown by course
            Map<String, Long> courseBreakdown = new HashMap<>();
            for (Admission admission : admissions) {
                String course = admission.getCourse();
                courseBreakdown.put(course, courseBreakdown.getOrDefault(course, 0L) + 1);
            }
            report.put("courseBreakdown", courseBreakdown);

            // Breakdown by status
            Map<String, Long> statusBreakdown = new HashMap<>();
            for (Admission admission : admissions) {
                Admission.AdmissionStatus status = admission.getStatus();
                statusBreakdown.put(status.name(), statusBreakdown.getOrDefault(status.name(), 0L) + 1);
            }
            report.put("statusBreakdown", statusBreakdown);

            // Total fee collected
            double totalFeeCollected = admissions.stream()
                .mapToDouble(admission -> admission.getFeePaid() != null ? admission.getFeePaid() : 0)
                .sum();
            report.put("totalFeeCollected", totalFeeCollected);

            // Total fee pending
            double totalFeePending = admissions.stream()
                .mapToDouble(admission -> admission.getFeePending() != null ? admission.getFeePending() : 0)
                .sum();
            report.put("totalFeePending", totalFeePending);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("report", report);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
}
