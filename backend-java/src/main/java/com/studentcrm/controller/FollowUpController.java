package com.studentcrm.controller;

import com.studentcrm.model.FollowUp;
import com.studentcrm.service.FollowUpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/followups")
@CrossOrigin(origins = "*")
public class FollowUpController {

    @Autowired
    private FollowUpService followUpService;

    @PostMapping
    public ResponseEntity<?> scheduleFollowUp(@RequestBody Map<String, Object> requestBody) {
        try {
            Long leadId = ((Number) requestBody.get("leadId")).longValue();
            Long counselorId = ((Number) requestBody.get("counselorId")).longValue();
            String user = (String) requestBody.getOrDefault("user", "System");

            FollowUp followUp = new FollowUp();
            followUp.setScheduledDate(java.time.LocalDateTime.parse((String) requestBody.get("scheduledDate")));
            followUp.setNotes((String) requestBody.get("notes"));
            
            if (requestBody.get("type") != null) {
                followUp.setType(FollowUp.FollowUpType.valueOf((String) requestBody.get("type")));
            }
            if (requestBody.get("mode") != null) {
                followUp.setMode(FollowUp.FollowUpMode.valueOf((String) requestBody.get("mode")));
            }

            FollowUp savedFollowUp = followUpService.scheduleFollowUp(leadId, counselorId, followUp, user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Follow-up scheduled successfully");
            response.put("followUp", savedFollowUp);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to schedule follow-up: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/counselor/{counselorId}")
    public ResponseEntity<?> getFollowUpsByCounselor(@PathVariable Long counselorId) {
        try {
            List<FollowUp> followUps = followUpService.getFollowUpsByCounselor(counselorId);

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

    @GetMapping("/lead/{leadId}")
    public ResponseEntity<?> getFollowUpsByLead(@PathVariable Long leadId) {
        try {
            List<FollowUp> followUps = followUpService.getFollowUpsByLead(leadId);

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

    @GetMapping("/counselor/{counselorId}/today")
    public ResponseEntity<?> getTodayFollowUps(@PathVariable Long counselorId) {
        try {
            List<FollowUp> followUps = followUpService.getTodayFollowUpsByCounselor(counselorId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("followUps", followUps);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch today's follow-ups: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/counselor/{counselorId}/missed")
    public ResponseEntity<?> getMissedFollowUps(@PathVariable Long counselorId) {
        try {
            List<FollowUp> followUps = followUpService.getMissedFollowUpsByCounselor(counselorId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("followUps", followUps);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch missed follow-ups: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/counselor/{counselorId}/upcoming")
    public ResponseEntity<?> getUpcomingFollowUps(@PathVariable Long counselorId) {
        try {
            List<FollowUp> followUps = followUpService.getUpcomingFollowUpsByCounselor(counselorId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("followUps", followUps);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch upcoming follow-ups: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/counselor/{counselorId}/overdue")
    public ResponseEntity<?> getOverdueFollowUps(@PathVariable Long counselorId) {
        try {
            List<FollowUp> followUps = followUpService.getOverdueFollowUpsByCounselor(counselorId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("followUps", followUps);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch overdue follow-ups: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{followUpId}")
    public ResponseEntity<?> updateFollowUp(@PathVariable Long followUpId, @RequestBody Map<String, Object> requestBody) {
        try {
            FollowUp followUpDetails = new FollowUp();
            
            if (requestBody.get("scheduledDate") != null) {
                followUpDetails.setScheduledDate(java.time.LocalDateTime.parse((String) requestBody.get("scheduledDate")));
            }
            followUpDetails.setNotes((String) requestBody.get("notes"));
            
            if (requestBody.get("type") != null) {
                followUpDetails.setType(FollowUp.FollowUpType.valueOf((String) requestBody.get("type")));
            }
            if (requestBody.get("status") != null) {
                followUpDetails.setStatus(FollowUp.FollowUpStatus.valueOf((String) requestBody.get("status")));
            }
            if (requestBody.get("mode") != null) {
                followUpDetails.setMode(FollowUp.FollowUpMode.valueOf((String) requestBody.get("mode")));
            }

            String user = (String) requestBody.getOrDefault("user", "System");
            FollowUp updatedFollowUp = followUpService.updateFollowUp(followUpId, followUpDetails, user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Follow-up updated successfully");
            response.put("followUp", updatedFollowUp);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to update follow-up: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PatchMapping("/{followUpId}/complete")
    public ResponseEntity<?> markAsCompleted(@PathVariable Long followUpId, @RequestBody Map<String, Object> requestBody) {
        try {
            String user = (String) requestBody.getOrDefault("user", "System");
            FollowUp updatedFollowUp = followUpService.markAsCompleted(followUpId, user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Follow-up marked as completed");
            response.put("followUp", updatedFollowUp);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to mark follow-up as completed: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{followUpId}")
    public ResponseEntity<?> deleteFollowUp(@PathVariable Long followUpId, @RequestBody(required = false) Map<String, Object> requestBody) {
        try {
            String user = requestBody != null ? (String) requestBody.getOrDefault("user", "System") : "System";
            followUpService.deleteFollowUp(followUpId, user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Follow-up deleted successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to delete follow-up: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
