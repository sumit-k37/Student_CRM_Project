package com.studentcrm.controller;

import com.studentcrm.model.Lead;
import com.studentcrm.service.LeadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/leads")
@CrossOrigin(origins = "*")
public class LeadController {

    @Autowired
    private LeadService leadService;

    @GetMapping
    public ResponseEntity<?> getAllLeads() {
        try {
            List<Lead> leads = leadService.getAllLeads();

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

    @PostMapping
    public ResponseEntity<?> addLead(@RequestBody Map<String, Object> requestBody) {
        try {
            Lead lead = new Lead();
            lead.setStudentName((String) requestBody.get("studentName"));
            lead.setPhone((String) requestBody.get("phone"));
            lead.setEmail((String) requestBody.get("email"));
            lead.setCollegeName((String) requestBody.get("collegeName"));
            lead.setUniversity((String) requestBody.get("university"));
            lead.setQualification((String) requestBody.get("qualification"));
            lead.setLocation((String) requestBody.get("location"));
            lead.setCourse((String) requestBody.get("course"));
            
            if (requestBody.get("source") != null) {
                lead.setSource(Lead.Source.valueOf((String) requestBody.get("source")));
            }
            
            String user = (String) requestBody.getOrDefault("user", "System");
            Lead savedLead = leadService.addLead(lead, user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Lead added successfully");
            response.put("lead", savedLead);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to add lead: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/import")
    public ResponseEntity<?> importLeads(@RequestBody Map<String, List<Lead>> requestBody) {
        try {
            List<Lead> leads = requestBody.get("leads");
            List<Lead> savedLeads = leadService.addLeads(leads);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", savedLeads.size() + " leads imported successfully");
            response.put("count", savedLeads.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to import leads: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{leadId}")
    public ResponseEntity<?> updateLead(@PathVariable Long leadId, @RequestBody Map<String, Object> requestBody) {
        try {
            Lead leadDetails = new Lead();
            leadDetails.setStudentName((String) requestBody.get("studentName"));
            leadDetails.setPhone((String) requestBody.get("phone"));
            leadDetails.setEmail((String) requestBody.get("email"));
            leadDetails.setCollegeName((String) requestBody.get("collegeName"));
            leadDetails.setUniversity((String) requestBody.get("university"));
            leadDetails.setQualification((String) requestBody.get("qualification"));
            leadDetails.setLocation((String) requestBody.get("location"));
            leadDetails.setCourse((String) requestBody.get("course"));
            
            if (requestBody.get("source") != null) {
                leadDetails.setSource(Lead.Source.valueOf((String) requestBody.get("source")));
            }
            if (requestBody.get("status") != null) {
                leadDetails.setStatus(Lead.Status.valueOf((String) requestBody.get("status")));
            }
            if (requestBody.get("stage") != null) {
                leadDetails.setStage(Lead.Stage.valueOf((String) requestBody.get("stage")));
            }
            
            String user = (String) requestBody.getOrDefault("user", "System");
            Lead updatedLead = leadService.updateLead(leadId, leadDetails, user);

            if (updatedLead != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Lead updated successfully");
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
            error.put("message", "Failed to update lead: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PatchMapping("/{leadId}/status")
    public ResponseEntity<?> updateLeadStatus(@PathVariable Long leadId, @RequestBody Map<String, Object> requestBody) {
        try {
            Lead.Status newStatus = Lead.Status.valueOf((String) requestBody.get("status"));
            String user = (String) requestBody.getOrDefault("user", "System");
            
            Lead updatedLead = leadService.updateLeadStatus(leadId, newStatus, user);

            if (updatedLead != null) {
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

    @PostMapping("/assign")
    public ResponseEntity<?> assignLeadToCounselor(@RequestBody Map<String, Object> requestBody) {
        try {
            Long leadId = ((Number) requestBody.get("leadId")).longValue();
            Long counselorId = ((Number) requestBody.get("counselorId")).longValue();
            String user = (String) requestBody.getOrDefault("user", "System");

            Lead assignedLead = leadService.assignLeadToCounselor(leadId, counselorId, user);

            if (assignedLead != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Lead assigned successfully");
                response.put("lead", assignedLead);

                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Lead or Counselor not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to assign lead: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{leadId}/assign-round-robin")
    public ResponseEntity<?> assignLeadRoundRobin(@PathVariable Long leadId, @RequestBody Map<String, Object> requestBody) {
        try {
            String user = (String) requestBody.getOrDefault("user", "System");
            Lead assignedLead = leadService.assignLeadRoundRobin(leadId, user);

            if (assignedLead != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Lead assigned via round-robin successfully");
                response.put("lead", assignedLead);

                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "No counselors available");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to assign lead: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchLeads(@RequestParam(required = false) String name,
                                        @RequestParam(required = false) String phone,
                                        @RequestParam(required = false) String course,
                                        @RequestParam(required = false) Long counselorId,
                                        @RequestParam(required = false) String source,
                                        @RequestParam(required = false) String status,
                                        @RequestParam(required = false) String location,
                                        @RequestParam(required = false) String startDate,
                                        @RequestParam(required = false) String endDate) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : null;
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : null;
            
            Lead.Source sourceEnum = source != null ? Lead.Source.valueOf(source) : null;
            Lead.Status statusEnum = status != null ? Lead.Status.valueOf(status) : null;

            List<Lead> leads = leadService.searchLeads(name, phone, course, counselorId, 
                                                      sourceEnum, statusEnum, location, start, end);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("leads", leads);
            response.put("count", leads.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to search leads: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/check-duplicate")
    public ResponseEntity<?> checkDuplicateLead(@RequestParam String phone) {
        try {
            List<Lead> duplicateLeads = leadService.checkDuplicateLeads(phone);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("duplicateLeads", duplicateLeads);
            response.put("count", duplicateLeads.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to check duplicate leads: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{leadId}")
    public ResponseEntity<?> deleteLead(@PathVariable Long leadId) {
        try {
            boolean deleted = leadService.deleteLead(leadId);

            if (deleted) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Lead deleted successfully");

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
            error.put("message", "Failed to delete lead: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
