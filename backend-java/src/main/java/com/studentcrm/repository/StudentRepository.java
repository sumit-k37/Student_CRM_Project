package com.studentcrm.repository;

import com.studentcrm.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByTrainer_TrainerId(Long trainerId);
    List<Student> findByCounselor_CounselorId(Long counselorId);
    List<Student> findByAdmission_AdmissionId(Long admissionId);
    List<Student> findByStatus(String status);
    List<Student> findByCourse(String course);
    Optional<Student> findByEmail(String email);
    Optional<Student> findByPhone(String phone);
    Optional<Student> findByUsername(String username);
    List<Student> findByStatusAndTrainer_TrainerId(String status, Long trainerId);
}
