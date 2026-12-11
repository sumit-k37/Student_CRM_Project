package com.studentcrm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "leads")
public class Lead {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long enquiryId;

    @Column(nullable = false)
    private String studentName;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String email;

    private String collegeName;
    private String university;
    private String qualification;
    private String location;
    private String course;

    @Enumerated(EnumType.STRING)
    private Source source;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Status status = Status.NEW_ENQUIRY;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Stage stage = Stage.Open;

    @ManyToOne
    @JoinColumn(name = "assigned_counselor_id")
    private Counselor assignedCounselor;

    @Column(nullable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    private LocalDateTime updatedDate;

    public enum Source {
        META, WEBSITE, GOOGLE, INSTAGRAM
    }

    public enum Status {
        NEW_ENQUIRY,
        CONTACTED,
        INTERESTED,
        DEMO_SCHEDULED,
        FOLLOW_UP,
        ADMISSION_CONFIRMED,
        FEES_PAID,
        STUDENT_ENROLLED,
        NOT_INTERESTED,
        LOST
    }

    public enum Stage {
        Open, CNR, Call_Back, Stage_2, Stage_2_5, Admission_done
    }

    // Constructors
    public Lead() {}

    public Lead(String studentName, String phone, String email, String course, Source source) {
        this.studentName = studentName;
        this.phone = phone;
        this.email = email;
        this.course = course;
        this.source = source;
    }

    // Getters and Setters
    public Long getEnquiryId() { return enquiryId; }
    public void setEnquiryId(Long enquiryId) { this.enquiryId = enquiryId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public Source getSource() { return source; }
    public void setSource(Source source) { this.source = source; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Stage getStage() { return stage; }
    public void setStage(Stage stage) { this.stage = stage; }

    public Counselor getAssignedCounselor() { return assignedCounselor; }
    public void setAssignedCounselor(Counselor assignedCounselor) { this.assignedCounselor = assignedCounselor; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public LocalDateTime getUpdatedDate() { return updatedDate; }
    public void setUpdatedDate(LocalDateTime updatedDate) { this.updatedDate = updatedDate; }
}
