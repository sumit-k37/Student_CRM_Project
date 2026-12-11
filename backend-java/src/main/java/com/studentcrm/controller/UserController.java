package com.studentcrm.controller;

import com.studentcrm.model.Admin;
import com.studentcrm.model.Counselor;
import com.studentcrm.model.Trainer;
import com.studentcrm.model.Student;
import com.studentcrm.service.AdminService;
import com.studentcrm.service.CounselorService;
import com.studentcrm.service.TrainerService;
import com.studentcrm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private CounselorService counselorService;

    @Autowired
    private TrainerService trainerService;

    @Autowired
    private StudentService studentService;

    @GetMapping
    public ResponseEntity<?> getAllUsers() {
        try {
            List<Map<String, Object>> allUsers = new ArrayList<>();

            // Add all admins
            adminService.getAllAdmins().forEach(admin -> {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", admin.getAdminId());
                userMap.put("name", admin.getName());
                userMap.put("email", admin.getEmail());
                userMap.put("phone", admin.getPhone());
                userMap.put("username", admin.getUsername());
                userMap.put("role", admin.getRole());
                userMap.put("status", admin.getStatus().toString());
                userMap.put("assignedLeadsCount", 0);
                allUsers.add(userMap);
            });

            // Add all counselors
            counselorService.getAllCounselors().forEach(counselor -> {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", counselor.getCounselorId());
                userMap.put("name", counselor.getName());
                userMap.put("email", counselor.getEmail());
                userMap.put("phone", counselor.getPhone());
                userMap.put("username", counselor.getUsername());
                userMap.put("role", counselor.getRole());
                userMap.put("status", counselor.getStatus().toString());
                userMap.put("assignedLeadsCount", counselor.getAssignedLeadsCount());
                allUsers.add(userMap);
            });

            // Add all trainers
            trainerService.getAllTrainers().forEach(trainer -> {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", trainer.getTrainerId());
                userMap.put("name", trainer.getName());
                userMap.put("email", trainer.getEmail());
                userMap.put("phone", trainer.getPhone());
                userMap.put("username", trainer.getUsername());
                userMap.put("role", trainer.getRole());
                userMap.put("status", trainer.getStatus());
                userMap.put("assignedLeadsCount", trainer.getAssignedStudentsCount());
                allUsers.add(userMap);
            });

            // Add all students
            studentService.getAllStudents().forEach(student -> {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", student.getStudentId());
                userMap.put("name", student.getName());
                userMap.put("email", student.getEmail());
                userMap.put("phone", student.getPhone());
                userMap.put("username", student.getUsername());
                userMap.put("role", "student");
                userMap.put("status", student.getStatus());
                userMap.put("assignedLeadsCount", 0);
                allUsers.add(userMap);
            });

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("users", allUsers);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch users: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping
    public ResponseEntity<?> addUser(@RequestBody Map<String, Object> userData) {
        try {
            String role = (String) userData.get("role");
            Object savedUser;

            if ("admin".equalsIgnoreCase(role)) {
                Admin admin = new Admin();
                admin.setName((String) userData.get("name"));
                admin.setEmail((String) userData.get("email"));
                admin.setPhone((String) userData.get("phone"));
                admin.setUsername((String) userData.get("username"));
                admin.setPassword((String) userData.get("password"));
                admin.setStatus(Admin.Status.valueOf((String) userData.getOrDefault("status", "Active")));
                savedUser = adminService.registerAdmin(admin);
            } else if ("counselor".equalsIgnoreCase(role)) {
                Counselor counselor = new Counselor();
                counselor.setName((String) userData.get("name"));
                counselor.setEmail((String) userData.get("email"));
                counselor.setPhone((String) userData.get("phone"));
                counselor.setUsername((String) userData.get("username"));
                counselor.setPassword((String) userData.get("password"));
                counselor.setStatus(Counselor.Status.valueOf((String) userData.getOrDefault("status", "Active")));
                savedUser = counselorService.addCounselor(counselor);
            } else if ("trainer".equalsIgnoreCase(role)) {
                Trainer trainer = new Trainer();
                trainer.setName((String) userData.get("name"));
                trainer.setEmail((String) userData.get("email"));
                trainer.setPhone((String) userData.get("phone"));
                trainer.setUsername((String) userData.get("username"));
                trainer.setPassword((String) userData.get("password"));
                trainer.setStatus((String) userData.getOrDefault("status", "Active"));
                savedUser = trainerService.addTrainer(trainer);
            } else if ("student".equalsIgnoreCase(role)) {
                Student student = new Student();
                student.setName((String) userData.get("name"));
                student.setEmail((String) userData.get("email"));
                student.setPhone((String) userData.get("phone"));
                student.setUsername((String) userData.get("username"));
                student.setPassword((String) userData.get("password"));
                student.setCourse((String) userData.getOrDefault("course", "General"));
                student.setStatus((String) userData.getOrDefault("status", "Active"));
                savedUser = studentService.addStudent(student);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Invalid role: " + role);
                return ResponseEntity.badRequest().body(error);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", role + " added successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to add user: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable Long userId, @RequestBody Map<String, Object> userData) {
        try {
            String role = (String) userData.get("role");
            Object updatedUser;

            if ("admin".equalsIgnoreCase(role)) {
                Admin adminDetails = new Admin();
                adminDetails.setName((String) userData.get("name"));
                adminDetails.setEmail((String) userData.get("email"));
                adminDetails.setPhone((String) userData.get("phone"));
                adminDetails.setStatus(Admin.Status.valueOf((String) userData.getOrDefault("status", "Active")));
                updatedUser = adminService.updateAdmin(userId, adminDetails);
            } else if ("counselor".equalsIgnoreCase(role)) {
                Counselor counselorDetails = new Counselor();
                counselorDetails.setName((String) userData.get("name"));
                counselorDetails.setEmail((String) userData.get("email"));
                counselorDetails.setPhone((String) userData.get("phone"));
                counselorDetails.setStatus(Counselor.Status.valueOf((String) userData.getOrDefault("status", "Active")));
                updatedUser = counselorService.updateCounselor(userId, counselorDetails);
            } else if ("trainer".equalsIgnoreCase(role)) {
                Trainer trainerDetails = new Trainer();
                trainerDetails.setName((String) userData.get("name"));
                trainerDetails.setEmail((String) userData.get("email"));
                trainerDetails.setPhone((String) userData.get("phone"));
                trainerDetails.setStatus((String) userData.getOrDefault("status", "Active"));
                updatedUser = trainerService.updateTrainer(userId, trainerDetails);
            } else if ("student".equalsIgnoreCase(role)) {
                Student studentDetails = new Student();
                studentDetails.setName((String) userData.get("name"));
                studentDetails.setEmail((String) userData.get("email"));
                studentDetails.setPhone((String) userData.get("phone"));
                studentDetails.setCourse((String) userData.getOrDefault("course", "General"));
                studentDetails.setStatus((String) userData.getOrDefault("status", "Active"));
                updatedUser = studentService.updateStudent(userId, studentDetails);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Invalid role: " + role);
                return ResponseEntity.badRequest().body(error);
            }

            if (updatedUser != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "User updated successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "User not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to update user: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId, @RequestParam String role) {
        try {
            boolean deleted = false;

            if ("admin".equalsIgnoreCase(role)) {
                deleted = adminService.deleteAdmin(userId);
            } else if ("counselor".equalsIgnoreCase(role)) {
                deleted = counselorService.deleteCounselor(userId);
            } else if ("trainer".equalsIgnoreCase(role)) {
                deleted = trainerService.deleteTrainer(userId);
            } else if ("student".equalsIgnoreCase(role)) {
                deleted = studentService.deleteStudent(userId);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "Invalid role: " + role);
                return ResponseEntity.badRequest().body(error);
            }

            if (deleted) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "User deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "User not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to delete user: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
