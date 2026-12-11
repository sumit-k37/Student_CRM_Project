package com.studentcrm.controller;

import com.studentcrm.model.Trainer;
import com.studentcrm.model.Student;
import com.studentcrm.service.TrainerService;
import com.studentcrm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/trainers")
@CrossOrigin(origins = "*")
public class TrainerController {

    @Autowired
    private TrainerService trainerService;

    @Autowired
    private StudentService studentService;

    @GetMapping
    public ResponseEntity<?> getAllTrainers() {
        try {
            List<Trainer> trainers = trainerService.getAllTrainers();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("trainers", trainers);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTrainerById(@PathVariable Long id) {
        try {
            Optional<Trainer> trainer = trainerService.getTrainerById(id);
            if (trainer.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("trainer", trainer.get());
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Trainer not found");
                return ResponseEntity.status(404).body(response);
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<?> addTrainer(@RequestBody Trainer trainer) {
        try {
            Trainer savedTrainer = trainerService.addTrainer(trainer);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("trainer", savedTrainer);
            response.put("message", "Trainer added successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTrainer(@PathVariable Long id, @RequestBody Trainer trainer) {
        try {
            Trainer updatedTrainer = trainerService.updateTrainer(id, trainer);
            if (updatedTrainer != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("trainer", updatedTrainer);
                response.put("message", "Trainer updated successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Trainer not found");
                return ResponseEntity.status(404).body(response);
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTrainer(@PathVariable Long id) {
        try {
            boolean deleted = trainerService.deleteTrainer(id);
            if (deleted) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Trainer deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Trainer not found");
                return ResponseEntity.status(404).body(response);
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/my-students")
    public ResponseEntity<?> getMyStudents(@RequestParam String username) {
        try {
            Optional<Trainer> trainer = trainerService.getTrainerByUsername(username);
            if (trainer.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Trainer not found");
                return ResponseEntity.status(404).body(response);
            }

            List<Student> students = trainerService.getTrainerStudents(trainer.get().getTrainerId());
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("students", students);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getTrainerStats(@RequestParam String username) {
        try {
            Optional<Trainer> trainer = trainerService.getTrainerByUsername(username);
            if (trainer.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Trainer not found");
                return ResponseEntity.status(404).body(response);
            }

            List<Student> students = trainerService.getTrainerStudents(trainer.get().getTrainerId());

            long totalStudents = students.size();
            long activeStudents = students.stream()
                    .filter(s -> "Active".equalsIgnoreCase(s.getStatus()))
                    .count();
            double avgAttendance = students.stream()
                    .mapToDouble(s -> s.getAttendancePercentage() != null ? s.getAttendancePercentage() : 0.0)
                    .average()
                    .orElse(0.0);
            int totalClasses = students.stream()
                    .mapToInt(s -> s.getTotalClasses() != null ? s.getTotalClasses() : 0)
                    .sum();

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalStudents", totalStudents);
            stats.put("activeStudents", activeStudents);
            stats.put("avgAttendance", Math.round(avgAttendance * 100.0) / 100.0);
            stats.put("totalClasses", totalClasses);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("stats", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/{id}/students")
    public ResponseEntity<?> getTrainerStudents(@PathVariable Long id) {
        try {
            List<Student> students = trainerService.getTrainerStudents(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("students", students);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/{trainerId}/assign-student/{studentId}")
    public ResponseEntity<?> assignStudentToTrainer(@PathVariable Long trainerId, @PathVariable Long studentId) {
        try {
            Student student = studentService.assignTrainerToStudent(studentId, trainerId);
            if (student != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("student", student);
                response.put("message", "Student assigned to trainer successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Failed to assign student to trainer");
                return ResponseEntity.status(400).body(response);
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
