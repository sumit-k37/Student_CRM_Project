package com.studentcrm.controller;

import com.studentcrm.config.JwtUtil;
import com.studentcrm.model.Admin;
import com.studentcrm.model.Trainer;
import com.studentcrm.model.Student;
import com.studentcrm.service.AdminService;
import com.studentcrm.service.CustomUserDetailsService;
import com.studentcrm.service.CounselorService;
import com.studentcrm.service.TrainerService;
import com.studentcrm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CounselorService counselorService;

    @Autowired
    private TrainerService trainerService;

    @Autowired
    private StudentService studentService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );

            final UserDetails userDetails = customUserDetailsService.loadUserByUsername(loginRequest.getUsername());
            final String role = customUserDetailsService.getUserRole(loginRequest.getUsername());
            final String token = jwtUtil.generateToken(userDetails, role);

            final Object user = customUserDetailsService.getUserByUsername(loginRequest.getUsername());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("token", token);
            response.put("user", createUserResponse(user, role));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Invalid credentials");
            return ResponseEntity.badRequest().body(error);
        }
    }

    private Map<String, Object> createUserResponse(Object user, String role) {
        Map<String, Object> userResponse = new HashMap<>();

        if ("ADMIN".equals(role)) {
            Admin admin = (Admin) user;
            userResponse.put("id", admin.getAdminId());
            userResponse.put("name", admin.getName());
            userResponse.put("email", admin.getEmail());
            userResponse.put("role", admin.getRole());
            userResponse.put("username", admin.getUsername());
        } else if ("counselor".equals(role)) {
            com.studentcrm.model.Counselor counselor = (com.studentcrm.model.Counselor) user;
            userResponse.put("id", counselor.getCounselorId());
            userResponse.put("name", counselor.getName());
            userResponse.put("email", counselor.getEmail());
            userResponse.put("role", counselor.getRole());
            userResponse.put("username", counselor.getUsername());
        } else if ("trainer".equals(role)) {
            Trainer trainer = (Trainer) user;
            userResponse.put("id", trainer.getTrainerId());
            userResponse.put("name", trainer.getName());
            userResponse.put("email", trainer.getEmail());
            userResponse.put("role", trainer.getRole());
            userResponse.put("username", trainer.getUsername());
        } else if ("student".equals(role)) {
            Student student = (Student) user;
            userResponse.put("id", student.getStudentId());
            userResponse.put("name", student.getName());
            userResponse.put("email", student.getEmail());
            userResponse.put("role", "student");
            userResponse.put("username", student.getUsername());
        }

        return userResponse;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        try {
            Object savedUser;
            String role = registerRequest.getRole();

            if ("counselor".equalsIgnoreCase(role)) {
                // Register as Counselor
                com.studentcrm.model.Counselor counselor = new com.studentcrm.model.Counselor(
                    registerRequest.getName(),
                    registerRequest.getEmail(),
                    registerRequest.getPhone(),
                    registerRequest.getUsername(),
                    registerRequest.getPassword()
                );
                savedUser = counselorService.addCounselor(counselor);
            } else if ("trainer".equalsIgnoreCase(role)) {
                // Register as Trainer
                Trainer trainer = new Trainer(
                    registerRequest.getName(),
                    registerRequest.getEmail(),
                    registerRequest.getPhone(),
                    registerRequest.getUsername(),
                    registerRequest.getPassword()
                );
                savedUser = trainerService.addTrainer(trainer);
            } else if ("student".equalsIgnoreCase(role)) {
                // Register as Student
                Student student = new Student(
                    registerRequest.getName(),
                    registerRequest.getUsername(),
                    registerRequest.getPassword(),
                    registerRequest.getPhone(),
                    registerRequest.getEmail(),
                    registerRequest.getCourse() != null ? registerRequest.getCourse() : "General"
                );
                savedUser = studentService.addStudent(student);
            } else {
                // Register as Admin (default)
                Admin admin = new Admin(
                    registerRequest.getName(),
                    registerRequest.getEmail(),
                    registerRequest.getPhone(),
                    registerRequest.getUsername(),
                    registerRequest.getPassword()
                );
                savedUser = adminService.registerAdmin(admin);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", role + " registered successfully");

            if (savedUser instanceof Admin) {
                Admin admin = (Admin) savedUser;
                response.put("user", Map.of(
                    "id", admin.getAdminId(),
                    "name", admin.getName(),
                    "email", admin.getEmail(),
                    "role", admin.getRole()
                ));
            } else if (savedUser instanceof com.studentcrm.model.Counselor) {
                com.studentcrm.model.Counselor counselor = (com.studentcrm.model.Counselor) savedUser;
                response.put("user", Map.of(
                    "id", counselor.getCounselorId(),
                    "name", counselor.getName(),
                    "email", counselor.getEmail(),
                    "role", counselor.getRole()
                ));
            } else if (savedUser instanceof Trainer) {
                Trainer trainer = (Trainer) savedUser;
                response.put("user", Map.of(
                    "id", trainer.getTrainerId(),
                    "name", trainer.getName(),
                    "email", trainer.getEmail(),
                    "role", trainer.getRole()
                ));
            } else if (savedUser instanceof Student) {
                Student student = (Student) savedUser;
                response.put("user", Map.of(
                    "id", student.getStudentId(),
                    "name", student.getName(),
                    "email", student.getEmail(),
                    "role", "student"
                ));
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Registration failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class RegisterRequest {
        private String name;
        private String email;
        private String phone;
        private String username;
        private String password;
        private String role;
        private String course;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getCourse() { return course; }
        public void setCourse(String course) { this.course = course; }
    }
}
