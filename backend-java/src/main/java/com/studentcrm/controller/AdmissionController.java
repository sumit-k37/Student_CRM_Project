package com.studentcrm.controller;

import com.studentcrm.model.Admission;
import com.studentcrm.model.Student;
import com.studentcrm.service.AdmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admissions")
@CrossOrigin(origins = "*")
public class AdmissionController {

    @Autowired
    private AdmissionService admissionService;

    @PostMapping("/convert")
    public ResponseEntity<?> convertToAdmission(@RequestBody Map<String, Object> requestBody) {
        try {
            Long leadId = ((Number) requestBody.get("leadId")).longValue();
            Long counselorId = ((Number) requestBody.get("counselorId")).longValue();
            String course = (String) requestBody.get("course");
            Double fee = ((Number) requestBody.get("fee")).doubleValue();
            String paymentMode = (String) requestBody.get("paymentMode");
            String remarks = (String) requestBody.getOrDefault("remarks", "");
            String user = (String) requestBody.getOrDefault("user", "System");

            Admission admission = admissionService.convertToAdmission(leadId, counselorId, course, fee, paymentMode, remarks, user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Lead converted to admission successfully");
            response.put("admission", admission);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to convert to admission: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{admissionId}/enroll")
    public ResponseEntity<?> enrollStudent(@PathVariable Long admissionId, @RequestBody Map<String, Object> requestBody) {
        try {
            String batch = (String) requestBody.get("batch");
            String user = (String) requestBody.getOrDefault("user", "System");

            Student student = admissionService.convertToStudent(admissionId, batch, user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Student enrolled successfully");
            response.put("student", student);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to enroll student: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/counselor/{counselorId}")
    public ResponseEntity<?> getAdmissionsByCounselor(@PathVariable Long counselorId) {
        try {
            var admissions = admissionService.getAdmissionsByCounselor(counselorId);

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

    @GetMapping("/trainer/{trainerId}")
    public ResponseEntity<?> getAdmissionsByTrainer(@PathVariable Long trainerId) {
        try {
            var admissions = admissionService.getAdmissionsByTrainer(trainerId);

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

    @GetMapping
    public ResponseEntity<?> getAllAdmissions() {
        try {
            var admissions = admissionService.getAllAdmissions();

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
}
