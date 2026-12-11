package com.studentcrm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "follow_ups")
public class FollowUp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long followUpId;

    @ManyToOne
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @ManyToOne
    @JoinColumn(name = "counselor_id", nullable = false)
    private Counselor counselor;

    @Column(nullable = false)
    private LocalDateTime scheduledDate;

    @Column
    private LocalDateTime completedDate;

    @Column(length = 1000)
    private String notes;

    @Enumerated(EnumType.STRING)
    private FollowUpStatus status;

    @Enumerated(EnumType.STRING)
    private FollowUpType type;

    @Enumerated(EnumType.STRING)
    private FollowUpMode mode;

    public enum FollowUpStatus {
        PENDING, COMPLETED, CANCELLED, RESCHEDULED
    }

    public enum FollowUpType {
        CALL_BACK, EMAIL_FOLLOWUP, MEETING, DOCUMENT_COLLECTION, DEMO
    }

    public enum FollowUpMode {
        PHONE_CALL, EMAIL, WHATSAPP, IN_PERSON, SMS
    }

    // Constructors
    public FollowUp() {}

    public FollowUp(Lead lead, Counselor counselor, LocalDateTime scheduledDate,
                   String notes, FollowUpType type) {
        this.lead = lead;
        this.counselor = counselor;
        this.scheduledDate = scheduledDate;
        this.notes = notes;
        this.type = type;
        this.status = FollowUpStatus.PENDING;
    }

    // Getters and Setters
    public Long getFollowUpId() { return followUpId; }
    public void setFollowUpId(Long followUpId) { this.followUpId = followUpId; }

    public Lead getLead() { return lead; }
    public void setLead(Lead lead) { this.lead = lead; }

    public Counselor getCounselor() { return counselor; }
    public void setCounselor(Counselor counselor) { this.counselor = counselor; }

    public LocalDateTime getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDateTime scheduledDate) { this.scheduledDate = scheduledDate; }

    public LocalDateTime getCompletedDate() { return completedDate; }
    public void setCompletedDate(LocalDateTime completedDate) { this.completedDate = completedDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public FollowUpStatus getStatus() { return status; }
    public void setStatus(FollowUpStatus status) { this.status = status; }

    public FollowUpType getType() { return type; }
    public void setType(FollowUpType type) { this.type = type; }

    public FollowUpMode getMode() { return mode; }
    public void setMode(FollowUpMode mode) { this.mode = mode; }
}
