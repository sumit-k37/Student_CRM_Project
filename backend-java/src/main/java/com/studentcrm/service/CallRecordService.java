package com.studentcrm.service;

import com.studentcrm.model.CallRecord;
import com.studentcrm.model.Counselor;
import com.studentcrm.model.Lead;
import com.studentcrm.repository.CallRecordRepository;
import com.studentcrm.repository.CounselorRepository;
import com.studentcrm.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CallRecordService {

    @Autowired
    private CallRecordRepository callRecordRepository;

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private CounselorRepository counselorRepository;

    public CallRecord addCallRecord(Long leadId, Long counselorId, CallRecord callRecord) {
        Optional<Lead> leadOpt = leadRepository.findById(leadId);
        Optional<Counselor> counselorOpt = counselorRepository.findById(counselorId);

        if (leadOpt.isPresent() && counselorOpt.isPresent()) {
            callRecord.setLead(leadOpt.get());
            callRecord.setCounselor(counselorOpt.get());
            callRecord.setCallDate(LocalDateTime.now());
            return callRecordRepository.save(callRecord);
        }
        throw new RuntimeException("Lead or Counselor not found");
    }

    public List<CallRecord> getCallRecordsByCounselor(Long counselorId) {
        return callRecordRepository.findByCounselor_CounselorIdOrderByCallDateDesc(counselorId);
    }

    public List<CallRecord> getCallRecordsByLead(Long leadId) {
        return callRecordRepository.findByLead_EnquiryIdOrderByCallDateDesc(leadId);
    }

    public Optional<CallRecord> getCallRecordById(Long callId) {
        return callRecordRepository.findById(callId);
    }

    public CallRecord updateCallRecord(Long callId, CallRecord updatedRecord) {
        Optional<CallRecord> existingRecord = callRecordRepository.findById(callId);
        if (existingRecord.isPresent()) {
            CallRecord record = existingRecord.get();
            record.setNotes(updatedRecord.getNotes());
            record.setCallType(updatedRecord.getCallType());
            record.setCallOutcome(updatedRecord.getCallOutcome());
            record.setFollowUpDate(updatedRecord.getFollowUpDate());
            return callRecordRepository.save(record);
        }
        throw new RuntimeException("Call record not found");
    }

    public void deleteCallRecord(Long callId) {
        callRecordRepository.deleteById(callId);
    }
}
