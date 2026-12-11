package com.studentcrm.service;

import com.studentcrm.model.Student;
import com.studentcrm.model.Trainer;
import com.studentcrm.model.Counselor;
import com.studentcrm.model.Admission;
import com.studentcrm.repository.StudentRepository;
import com.studentcrm.repository.TrainerRepository;
import com.studentcrm.repository.CounselorRepository;
import com.studentcrm.repository.AdmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private CounselorRepository counselorRepository;

    @Autowired
    private AdmissionRepository admissionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    public Optional<Student> getStudentByUsername(String username) {
        return studentRepository.findByUsername(username);
    }

    public Student addStudent(Student student) {
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        student.setCreatedDate(LocalDateTime.now());
        student.setUpdatedDate(LocalDateTime.now());
        student.setEnrollmentDate(LocalDateTime.now());
        student.setTotalClasses(0);
        student.setAttendedClasses(0);
        student.setAttendancePercentage(0.0);
        return studentRepository.save(student);
    }

    public Student updateStudent(Long id, Student studentDetails) {
        Optional<Student> optionalStudent = studentRepository.findById(id);
        if (optionalStudent.isPresent()) {
            Student student = optionalStudent.get();
            student.setName(studentDetails.getName());
            student.setPhone(studentDetails.getPhone());
            student.setEmail(studentDetails.getEmail());
            student.setCourse(studentDetails.getCourse());
            student.setStatus(studentDetails.getStatus());
            student.setUpdatedDate(LocalDateTime.now());
            return studentRepository.save(student);
        }
        return null;
    }

    public boolean deleteStudent(Long id) {
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Student assignTrainerToStudent(Long studentId, Long trainerId) {
        Optional<Student> optionalStudent = studentRepository.findById(studentId);
        Optional<Trainer> optionalTrainer = trainerRepository.findById(trainerId);

        if (optionalStudent.isPresent() && optionalTrainer.isPresent()) {
            Student student = optionalStudent.get();
            Trainer trainer = optionalTrainer.get();
            student.setTrainer(trainer);
            student.setUpdatedDate(LocalDateTime.now());
            Student savedStudent = studentRepository.save(student);

            // Update trainer's assigned students count
            updateTrainerStudentCount(trainerId);

            return savedStudent;
        }
        return null;
    }

    public Student assignCounselorToStudent(Long studentId, Long counselorId) {
        Optional<Student> optionalStudent = studentRepository.findById(studentId);
        Optional<Counselor> optionalCounselor = counselorRepository.findById(counselorId);

        if (optionalStudent.isPresent() && optionalCounselor.isPresent()) {
            Student student = optionalStudent.get();
            Counselor counselor = optionalCounselor.get();
            student.setCounselor(counselor);
            student.setUpdatedDate(LocalDateTime.now());
            return studentRepository.save(student);
        }
        return null;
    }

    public Student linkAdmissionToStudent(Long studentId, Long admissionId) {
        Optional<Student> optionalStudent = studentRepository.findById(studentId);
        Optional<Admission> optionalAdmission = admissionRepository.findById(admissionId);

        if (optionalStudent.isPresent() && optionalAdmission.isPresent()) {
            Student student = optionalStudent.get();
            Admission admission = optionalAdmission.get();
            student.setAdmission(admission);
            student.setUpdatedDate(LocalDateTime.now());
            return studentRepository.save(student);
        }
        return null;
    }

    public Student markAttendance(Long studentId, boolean attended) {
        Optional<Student> optionalStudent = studentRepository.findById(studentId);
        if (optionalStudent.isPresent()) {
            Student student = optionalStudent.get();
            student.setTotalClasses(student.getTotalClasses() + 1);
            if (attended) {
                student.setAttendedClasses(student.getAttendedClasses() + 1);
            }
            
            // Calculate attendance percentage
            if (student.getTotalClasses() > 0) {
                double percentage = (student.getAttendedClasses() * 100.0) / student.getTotalClasses();
                student.setAttendancePercentage(Math.round(percentage * 100.0) / 100.0);
            }
            
            student.setUpdatedDate(LocalDateTime.now());
            return studentRepository.save(student);
        }
        return null;
    }

    public List<Student> getStudentsByTrainer(Long trainerId) {
        return studentRepository.findByTrainer_TrainerId(trainerId);
    }

    public List<Student> getStudentsByCounselor(Long counselorId) {
        return studentRepository.findByCounselor_CounselorId(counselorId);
    }

    public List<Student> getStudentsByStatus(String status) {
        return studentRepository.findByStatus(status);
    }

    public List<Student> getStudentsByCourse(String course) {
        return studentRepository.findByCourse(course);
    }

    private void updateTrainerStudentCount(Long trainerId) {
        Optional<Trainer> trainer = trainerRepository.findById(trainerId);
        if (trainer.isPresent()) {
            long count = studentRepository.findByTrainer_TrainerId(trainerId).size();
            trainer.get().setAssignedStudentsCount((int) count);
            trainerRepository.save(trainer.get());
        }
    }
}
