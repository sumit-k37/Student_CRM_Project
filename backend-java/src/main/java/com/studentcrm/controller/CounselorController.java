package com.studentcrm.controller;

import com.studentcrm.model.Admission;
import com.studentcrm.model.CallRecord;
import com.studentcrm.model.FollowUp;
import com.studentcrm.model.Lead;
import com.studentcrm.service.AdmissionService;
import com.studentcrm.service.CallRecordService;
import com.studentcrm.service.CounselorService;
import com.studentcrm.service.FollowUpService;
import com.studentcrm.service.LeadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/counselor")
@CrossOrigin(origins = "*")
public class CounselorController {

    @Autowired
    private CounselorService counselorService;

    @Autowired
    private LeadService leadService;

    @Autowired
    private CallRecordService callRecordService;

    @Autowired
    private FollowUpService followUpService;

    @Autowired
    private AdmissionService admissionService;

    @GetMapping("/leads")
    public ResponseEntity<?> getMyLeads(@RequestParam String username) {
        try {
            // Get counselor by username
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            List<Lead> leads = leadService.getLeadsByCounselor(counselor.get().getCounselorId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("leads", leads);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch leads: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/leads")
    public ResponseEntity<?> addLead(@RequestBody Map<String, Object> requestBody) {
        try {
            String username = (String) requestBody.get("username");
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            Lead lead = new Lead();
            lead.setStudentName((String) requestBody.get("studentName"));
            lead.setPhone((String) requestBody.get("phone"));
            lead.setEmail((String) requestBody.get("email"));
            lead.setCollegeName((String) requestBody.get("college"));
            lead.setUniversity((String) requestBody.get("university"));
            lead.setQualification((String) requestBody.get("qualification"));
            lead.setLocation((String) requestBody.get("location"));
            lead.setCourse((String) requestBody.get("course"));
            
            if (requestBody.get("source") != null) {
                lead.setSource(Lead.Source.valueOf((String) requestBody.get("source")));
            }
            
            // Set default status and stage
            lead.setStatus(Lead.Status.NEW_ENQUIRY);
            lead.setStage(Lead.Stage.Open);
            
            // Assign to the counselor
            lead.setAssignedCounselor(counselor.get());
            
            String user = username;
            System.out.println("Attempting to save lead: " + lead.getStudentName());
            Lead savedLead = leadService.addLead(lead, user);
            System.out.println("Lead saved successfully: " + savedLead.getEnquiryId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Lead added successfully");
            response.put("lead", savedLead);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to add lead: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getCounselorStats(@RequestParam String username) {
        try {
            // Get counselor by username
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            Long counselorId = counselor.get().getCounselorId();
            List<Lead> leads = leadService.getLeadsByCounselor(counselorId);
            List<FollowUp> followUps = followUpService.getFollowUpsByCounselor(counselorId);
            List<CallRecord> callRecords = callRecordService.getCallRecordsByCounselor(counselorId);

            // Get today's date
            java.time.LocalDateTime todayStart = java.time.LocalDateTime.now().toLocalDate().atStartOfDay();
            java.time.LocalDateTime todayEnd = java.time.LocalDateTime.now().toLocalDate().atTime(23, 59, 59);

            // Calculate stats
            long totalLeads = leads.size();
            long todayNewEnquiries = leads.stream()
                .filter(lead -> lead.getCreatedDate() != null && 
                    lead.getCreatedDate().isAfter(todayStart) && 
                    lead.getCreatedDate().isBefore(todayEnd))
                .count();
            long todayFollowUps = followUps.stream()
                .filter(fu -> fu.getScheduledDate() != null && 
                    fu.getScheduledDate().isAfter(todayStart) && 
                    fu.getScheduledDate().isBefore(todayEnd))
                .count();
            long missedFollowUps = followUps.stream()
                .filter(fu -> fu.getScheduledDate() != null && 
                    fu.getScheduledDate().isBefore(java.time.LocalDateTime.now()) && 
                    fu.getStatus() != com.studentcrm.model.FollowUp.FollowUpStatus.COMPLETED)
                .count();
            long admissionsDone = leads.stream()
                .filter(lead -> lead.getStatus() == com.studentcrm.model.Lead.Status.ADMISSION_CONFIRMED ||
                    lead.getStatus() == com.studentcrm.model.Lead.Status.FEES_PAID ||
                    lead.getStatus() == com.studentcrm.model.Lead.Status.STUDENT_ENROLLED)
                .count();
            long pendingLeads = leads.stream()
                .filter(lead -> lead.getStatus() == com.studentcrm.model.Lead.Status.NEW_ENQUIRY ||
                    lead.getStatus() == com.studentcrm.model.Lead.Status.CONTACTED ||
                    lead.getStatus() == com.studentcrm.model.Lead.Status.INTERESTED ||
                    lead.getStatus() == com.studentcrm.model.Lead.Status.DEMO_SCHEDULED ||
                    lead.getStatus() == com.studentcrm.model.Lead.Status.FOLLOW_UP)
                .count();
            long totalCallsMade = callRecords.size();

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalLeads", totalLeads);
            stats.put("todayNewEnquiries", todayNewEnquiries);
            stats.put("todayFollowUps", todayFollowUps);
            stats.put("missedFollowUps", missedFollowUps);
            stats.put("admissionsDone", admissionsDone);
            stats.put("pendingLeads", pendingLeads);
            stats.put("totalCallsMade", totalCallsMade);
            stats.put("counselorId", counselorId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("stats", stats);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Call Record endpoints
    @PostMapping("/leads/{leadId}/call-records")
    public ResponseEntity<?> addCallRecord(@PathVariable Long leadId, @RequestParam String username, @RequestBody CallRecord callRecord) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            CallRecord savedRecord = callRecordService.addCallRecord(leadId, counselor.get().getCounselorId(), callRecord);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("callRecord", savedRecord);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to add call record: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/call-records")
    public ResponseEntity<?> getMyCallRecords(@RequestParam String username) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            List<CallRecord> callRecords = callRecordService.getCallRecordsByCounselor(counselor.get().getCounselorId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("callRecords", callRecords);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch call records: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/leads/{leadId}/call-records")
    public ResponseEntity<?> getCallRecordsForLead(@PathVariable Long leadId, @RequestParam String username) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            List<CallRecord> callRecords = callRecordService.getCallRecordsByLead(leadId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("callRecords", callRecords);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch call records: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Follow-up endpoints
    @PostMapping("/leads/{leadId}/follow-ups")
    public ResponseEntity<?> scheduleFollowUp(@PathVariable Long leadId, @RequestParam String username, @RequestBody FollowUp followUp) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            String user = username;
            FollowUp savedFollowUp = followUpService.scheduleFollowUp(leadId, counselor.get().getCounselorId(), followUp, user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("followUp", savedFollowUp);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to schedule follow-up: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/follow-ups")
    public ResponseEntity<?> getMyFollowUps(@RequestParam String username) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            List<FollowUp> followUps = followUpService.getFollowUpsByCounselor(counselor.get().getCounselorId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("followUps", followUps);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch follow-ups: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/follow-ups/pending")
    public ResponseEntity<?> getMyPendingFollowUps(@RequestParam String username) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            List<FollowUp> followUps = followUpService.getPendingFollowUpsByCounselor(counselor.get().getCounselorId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("followUps", followUps);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch pending follow-ups: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/follow-ups/{followUpId}/complete")
    public ResponseEntity<?> completeFollowUp(@PathVariable Long followUpId, @RequestParam String username) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            String user = username;
            FollowUp completedFollowUp = followUpService.markAsCompleted(followUpId, user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("followUp", completedFollowUp);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to complete follow-up: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Admission conversion endpoints
    @PostMapping("/leads/{leadId}/convert-to-admission")
    public ResponseEntity<?> convertToAdmission(@PathVariable Long leadId, @RequestParam String username, 
            @RequestBody Map<String, Object> admissionData) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            String course = (String) admissionData.get("course");
            Double fee = Double.valueOf(admissionData.get("fee").toString());
            String paymentMode = (String) admissionData.get("paymentMode");
            String remarks = (String) admissionData.get("remarks");
            String user = username;

            Admission admission = admissionService.convertToAdmission(leadId, counselor.get().getCounselorId(), 
                    course, fee, paymentMode, remarks, user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("admission", admission);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to convert to admission: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/admissions")
    public ResponseEntity<?> getMyAdmissions(@RequestParam String username) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            List<Admission> admissions = admissionService.getAdmissionsByCounselor(counselor.get().getCounselorId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("admissions", admissions);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch admissions: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/performance")
    public ResponseEntity<?> getMyPerformance(@RequestParam String username) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            Long counselorId = counselor.get().getCounselorId();
            List<Lead> leads = leadService.getLeadsByCounselor(counselorId);
            List<CallRecord> callRecords = callRecordService.getCallRecordsByCounselor(counselorId);
            List<FollowUp> followUps = followUpService.getFollowUpsByCounselor(counselorId);
            List<Admission> admissions = admissionService.getAdmissionsByCounselor(counselorId);

            long totalCalls = callRecords.size();
            long convertedLeads = leads.stream()
                .filter(lead -> lead.getStatus() == Lead.Status.STUDENT_ENROLLED)
                .count();
            long completedFollowUps = followUps.stream()
                .filter(fu -> fu.getStatus() == FollowUp.FollowUpStatus.COMPLETED)
                .count();
            double conversionRate = leads.size() > 0 ? (convertedLeads * 100.0 / leads.size()) : 0;

            Map<String, Object> performance = new HashMap<>();
            performance.put("totalCalls", totalCalls);
            performance.put("convertedLeads", convertedLeads);
            performance.put("conversionRate", conversionRate);
            performance.put("completedFollowUps", completedFollowUps);
            performance.put("totalAdmissions", admissions.size());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("performance", performance);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch performance: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/leads/{leadId}/status")
    public ResponseEntity<?> updateLeadStatus(@PathVariable Long leadId, @RequestParam String username, 
            @RequestBody Map<String, Object> requestBody) {
        try {
            var counselor = counselorService.getCounselorByUsername(username);
            if (counselor.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Counselor not found");
                return ResponseEntity.badRequest().body(error);
            }

            Lead.Status newStatus = Lead.Status.valueOf((String) requestBody.get("status"));
            Lead.Stage newStage = Lead.Stage.valueOf((String) requestBody.get("stage"));
            String user = username;
            
            Lead updatedLead = leadService.updateLeadStatus(leadId, newStatus, user);
            if (updatedLead != null) {
                // Also update the stage
                updatedLead.setStage(newStage);
                leadService.updateLead(leadId, updatedLead, user);
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Lead status updated successfully");
                response.put("lead", updatedLead);
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Lead not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to update lead status: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
