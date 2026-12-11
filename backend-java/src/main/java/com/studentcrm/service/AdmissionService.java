package com.studentcrm.service;

import com.studentcrm.model.Admission;
import com.studentcrm.model.Counselor;
import com.studentcrm.model.Lead;
import com.studentcrm.model.Student;
import com.studentcrm.repository.AdmissionRepository;
import com.studentcrm.repository.CounselorRepository;
import com.studentcrm.repository.LeadRepository;
import com.studentcrm.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class AdmissionService {

    @Autowired
    private AdmissionRepository admissionRepository;

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private CounselorRepository counselorRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private StudentService studentService;

    @Transactional
    public Admission convertToAdmission(Long leadId, Long counselorId, String course, Double fee, String paymentMode, String remarks, String user) {
        Optional<Lead> leadOpt = leadRepository.findById(leadId);
        if (leadOpt.isEmpty()) {
            throw new RuntimeException("Lead not found");
        }

        Optional<Counselor> counselorOpt = counselorRepository.findById(counselorId);
        if (counselorOpt.isEmpty()) {
            throw new RuntimeException("Counselor not found");
        }

        Lead lead = leadOpt.get();
        Counselor counselor = counselorOpt.get();

        // Check if admission already exists
        Optional<Admission> existingAdmission = admissionRepository.findByLead_EnquiryId(leadId);
        if (existingAdmission.isPresent()) {
            throw new RuntimeException("Admission already exists for this lead");
        }

        // Generate admission number (ADM-YYYYMMDD-XXXX)
        String admissionNumber = generateAdmissionNumber();

        // Create admission
        Admission admission = new Admission(lead, counselor, course, fee, paymentMode);
        admission.setAdmissionNumber(admissionNumber);
        admission.setRemarks(remarks);

        // Update lead status to ADMISSION_CONFIRMED
        lead.setStatus(Lead.Status.ADMISSION_CONFIRMED);
        lead.setUpdatedDate(LocalDateTime.now());
        leadRepository.save(lead);

        // Save admission
        Admission savedAdmission = admissionRepository.save(admission);

        // Log activity
        activityLogService.logActivity(lead, "Admission Created", user, 
            "Admission created with number " + admissionNumber + " for course " + course);

        return savedAdmission;
    }

    private String generateAdmissionNumber() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = LocalDateTime.now().format(formatter);
        
        // Get count of admissions today
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        long countToday = admissionRepository.countByAdmissionDateBetween(startOfDay, endOfDay);
        
        // Generate 4-digit sequence number
        String sequence = String.format("%04d", countToday + 1);
        
        return "ADM-" + datePart + "-" + sequence;
    }

    @Transactional
    public Student convertToStudent(Long admissionId, String batch, String user) {
        Optional<Admission> admissionOpt = admissionRepository.findById(admissionId);
        if (admissionOpt.isEmpty()) {
            throw new RuntimeException("Admission not found");
        }

        Admission admission = admissionOpt.get();
        Lead lead = admission.getLead();

        // Check if student already exists for this lead
        Optional<Student> existingStudent = studentRepository.findByEmail(lead.getEmail());
        if (existingStudent.isPresent()) {
            throw new RuntimeException("Student already exists for this lead");
        }

        // Create student from lead
        Student student = new Student();
        student.setName(lead.getStudentName());
        student.setEmail(lead.getEmail());
        student.setPhone(lead.getPhone());
        student.setCourse(admission.getCourse());
        student.setCounselor(admission.getCounselor());
        student.setStatus("Active");
        
        // Generate username from email
        String username = lead.getEmail().split("@")[0];
        student.setUsername(username);
        
        // Set default password (should be changed on first login)
        student.setPassword("password123");

        // Save student
        Student savedStudent = studentService.addStudent(student);

        // Update lead status to STUDENT_ENROLLED
        lead.setStatus(Lead.Status.STUDENT_ENROLLED);
        lead.setUpdatedDate(LocalDateTime.now());
        leadRepository.save(lead);

        // Update admission status
        admission.setStatus(Admission.AdmissionStatus.ACTIVE);
        admissionRepository.save(admission);

        // Log activity
        activityLogService.logActivity(lead, "Student Enrolled", user, 
            "Student enrolled in batch " + batch + " with ID: " + savedStudent.getStudentId());

        return savedStudent;
    }

    public List<Admission> getAdmissionsByCounselor(Long counselorId) {
        return admissionRepository.findByCounselor_CounselorId(counselorId);
    }

    public List<Admission> getAdmissionsByTrainer(Long trainerId) {
        return admissionRepository.findByTrainer_CounselorId(trainerId);
    }

    public Optional<Admission> getAdmissionByLead(Long leadId) {
        return admissionRepository.findByLead_EnquiryId(leadId);
    }

    @Transactional
    public Admission assignTrainer(Long admissionId, Long trainerId) {
        Optional<Admission> admissionOpt = admissionRepository.findById(admissionId);
        if (admissionOpt.isEmpty()) {
            throw new RuntimeException("Admission not found");
        }

        Optional<Counselor> trainerOpt = counselorRepository.findById(trainerId);
        if (trainerOpt.isEmpty()) {
            throw new RuntimeException("Trainer not found");
        }

        Admission admission = admissionOpt.get();
        admission.setTrainer(trainerOpt.get());

        return admissionRepository.save(admission);
    }

    @Transactional
    public Admission updateFeePayment(Long admissionId, Double amountPaid) {
        Optional<Admission> admissionOpt = admissionRepository.findById(admissionId);
        if (admissionOpt.isEmpty()) {
            throw new RuntimeException("Admission not found");
        }

        Admission admission = admissionOpt.get();
        admission.setFeePaid(admission.getFeePaid() + amountPaid);
        admission.setFeePending(admission.getFee() - admission.getFeePaid());

        return admissionRepository.save(admission);
    }

    public List<Admission> getAllAdmissions() {
        return admissionRepository.findAll();
    }

    public long getTotalAdmissionsCount() {
        return admissionRepository.count();
    }
}
