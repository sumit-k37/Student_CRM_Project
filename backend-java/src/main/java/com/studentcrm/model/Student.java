package com.studentcrm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
public class Student {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;
    
    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String course;
    
    @ManyToOne
    @JoinColumn(name = "trainer_id")
    private Trainer trainer;
    
    @ManyToOne
    @JoinColumn(name = "counselor_id")
    private Counselor counselor;
    
    @ManyToOne
    @JoinColumn(name = "admission_id")
    private Admission admission;
    
    @Column(nullable = false)
    private String status = "Active";
    
    @Column
    private Integer totalClasses = 0;
    
    @Column
    private Integer attendedClasses = 0;
    
    @Column
    private Double attendancePercentage = 0.0;
    
    @Column(name = "enrollment_date")
    private LocalDateTime enrollmentDate;
    
    @Column(name = "created_date")
    private LocalDateTime createdDate;
    
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
    
    // Constructors
    public Student() {}

    public Student(String name, String username, String password, String phone, String email, String course) {
        this.name = name;
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.email = email;
        this.course = course;
    }

    public Student(String name, String phone, String email, String course) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.course = course;
    }
    
    // Getters and Setters
    public Long getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getCourse() {
        return course;
    }
    
    public void setCourse(String course) {
        this.course = course;
    }
    
    public Trainer getTrainer() {
        return trainer;
    }
    
    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
    }
    
    public Counselor getCounselor() {
        return counselor;
    }
    
    public void setCounselor(Counselor counselor) {
        this.counselor = counselor;
    }
    
    public Admission getAdmission() {
        return admission;
    }
    
    public void setAdmission(Admission admission) {
        this.admission = admission;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Integer getTotalClasses() {
        return totalClasses;
    }
    
    public void setTotalClasses(Integer totalClasses) {
        this.totalClasses = totalClasses;
    }
    
    public Integer getAttendedClasses() {
        return attendedClasses;
    }
    
    public void setAttendedClasses(Integer attendedClasses) {
        this.attendedClasses = attendedClasses;
    }
    
    public Double getAttendancePercentage() {
        return attendancePercentage;
    }
    
    public void setAttendancePercentage(Double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }
    
    public LocalDateTime getEnrollmentDate() {
        return enrollmentDate;
    }
    
    public void setEnrollmentDate(LocalDateTime enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }
    
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }
    
    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }
    
    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }
}
