package com.studentcrm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "admissions")
public class Admission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long admissionId;

    @Column(nullable = false, unique = true)
    private String admissionNumber;

    @ManyToOne
    @JoinColumn(name = "lead_id", nullable = false, unique = true)
    private Lead lead;

    @ManyToOne
    @JoinColumn(name = "counselor_id", nullable = false)
    private Counselor counselor;

    @ManyToOne
    @JoinColumn(name = "trainer_id")
    private Counselor trainer;

    @Column(nullable = false)
    private String course;

    @Column(nullable = false)
    private Double fee;

    @Column
    private Double feePaid;

    @Column
    private Double feePending;

    @Column
    private String paymentMode;

    @Column(nullable = false)
    private LocalDateTime admissionDate;

    @Column(length = 1000)
    private String remarks;

    @Enumerated(EnumType.STRING)
    private AdmissionStatus status;

    public enum AdmissionStatus {
        ACTIVE, COMPLETED, DROPPED, ON_HOLD
    }

    // Constructors
    public Admission() {}

    public Admission(Lead lead, Counselor counselor, String course, Double fee, String paymentMode) {
        this.lead = lead;
        this.counselor = counselor;
        this.course = course;
        this.fee = fee;
        this.feePaid = 0.0;
        this.feePending = fee;
        this.paymentMode = paymentMode;
        this.admissionDate = LocalDateTime.now();
        this.status = AdmissionStatus.ACTIVE;
    }

    // Getters and Setters
    public Long getAdmissionId() { return admissionId; }
    public void setAdmissionId(Long admissionId) { this.admissionId = admissionId; }

    public String getAdmissionNumber() { return admissionNumber; }
    public void setAdmissionNumber(String admissionNumber) { this.admissionNumber = admissionNumber; }

    public Lead getLead() { return lead; }
    public void setLead(Lead lead) { this.lead = lead; }

    public Counselor getCounselor() { return counselor; }
    public void setCounselor(Counselor counselor) { this.counselor = counselor; }

    public Counselor getTrainer() { return trainer; }
    public void setTrainer(Counselor trainer) { this.trainer = trainer; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public Double getFee() { return fee; }
    public void setFee(Double fee) { this.fee = fee; }

    public Double getFeePaid() { return feePaid; }
    public void setFeePaid(Double feePaid) { this.feePaid = feePaid; }

    public Double getFeePending() { return feePending; }
    public void setFeePending(Double feePending) { this.feePending = feePending; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public LocalDateTime getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(LocalDateTime admissionDate) { this.admissionDate = admissionDate; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public AdmissionStatus getStatus() { return status; }
    public void setStatus(AdmissionStatus status) { this.status = status; }
}
