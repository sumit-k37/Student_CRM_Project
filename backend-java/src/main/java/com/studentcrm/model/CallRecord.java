package com.studentcrm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "call_records")
public class CallRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long callId;

    @ManyToOne
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @ManyToOne
    @JoinColumn(name = "counselor_id", nullable = false)
    private Counselor counselor;

    @Column(nullable = false)
    private LocalDateTime callDate;

    @Column(length = 1000)
    private String notes;

    @Enumerated(EnumType.STRING)
    private CallType callType;

    @Enumerated(EnumType.STRING)
    private CallOutcome callOutcome;

    @Column
    private LocalDateTime followUpDate;

    public enum CallType {
        INBOUND, OUTBOUND
    }

    public enum CallOutcome {
        CONNECTED, NO_ANSWER, BUSY, WRONG_NUMBER, CALL_BACK_REQUESTED, CONVERTED
    }

    // Constructors
    public CallRecord() {}

    public CallRecord(Lead lead, Counselor counselor, LocalDateTime callDate, String notes,
                     CallType callType, CallOutcome callOutcome, LocalDateTime followUpDate) {
        this.lead = lead;
        this.counselor = counselor;
        this.callDate = callDate;
        this.notes = notes;
        this.callType = callType;
        this.callOutcome = callOutcome;
        this.followUpDate = followUpDate;
    }

    // Getters and Setters
    public Long getCallId() { return callId; }
    public void setCallId(Long callId) { this.callId = callId; }

    public Lead getLead() { return lead; }
    public void setLead(Lead lead) { this.lead = lead; }

    public Counselor getCounselor() { return counselor; }
    public void setCounselor(Counselor counselor) { this.counselor = counselor; }

    public LocalDateTime getCallDate() { return callDate; }
    public void setCallDate(LocalDateTime callDate) { this.callDate = callDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public CallType getCallType() { return callType; }
    public void setCallType(CallType callType) { this.callType = callType; }

    public CallOutcome getCallOutcome() { return callOutcome; }
    public void setCallOutcome(CallOutcome callOutcome) { this.callOutcome = callOutcome; }

    public LocalDateTime getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(LocalDateTime followUpDate) { this.followUpDate = followUpDate; }
}
