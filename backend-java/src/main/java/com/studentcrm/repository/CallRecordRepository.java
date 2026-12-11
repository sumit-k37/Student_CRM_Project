package com.studentcrm.repository;

import com.studentcrm.model.CallRecord;
import com.studentcrm.model.Counselor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CallRecordRepository extends JpaRepository<CallRecord, Long> {
    List<CallRecord> findByCounselor_CounselorIdOrderByCallDateDesc(Long counselorId);
    List<CallRecord> findByLead_EnquiryIdOrderByCallDateDesc(Long leadId);
}
