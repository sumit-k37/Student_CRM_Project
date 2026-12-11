package com.studentcrm.controller;

import com.studentcrm.model.ActivityLog;
import com.studentcrm.service.ActivityLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activity-logs")
@CrossOrigin(origins = "*")
public class ActivityLogController {

    @Autowired
    private ActivityLogService activityLogService;

    @GetMapping("/lead/{leadId}")
    public ResponseEntity<?> getActivitiesByLead(@PathVariable Long leadId) {
        try {
            List<ActivityLog> activities = activityLogService.getActivitiesByLead(leadId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("activities", activities);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch activities: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/user/{user}")
    public ResponseEntity<?> getActivitiesByUser(@PathVariable String user) {
        try {
            List<ActivityLog> activities = activityLogService.getActivitiesByUser(user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("activities", activities);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch activities: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/date-range")
    public ResponseEntity<?> getActivitiesByDateRange(
            @RequestParam String start,
            @RequestParam String end) {
        try {
            LocalDateTime startDate = LocalDateTime.parse(start);
            LocalDateTime endDate = LocalDateTime.parse(end);
            List<ActivityLog> activities = activityLogService.getActivitiesByDateRange(startDate, endDate);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("activities", activities);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch activities: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchByAction(@RequestParam String action) {
        try {
            List<ActivityLog> activities = activityLogService.searchByAction(action);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("activities", activities);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to search activities: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
