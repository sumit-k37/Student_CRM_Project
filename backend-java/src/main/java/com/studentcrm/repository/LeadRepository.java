package com.studentcrm.repository;

import com.studentcrm.model.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {
    List<Lead> findBySource(Lead.Source source);
    List<Lead> findByStage(Lead.Stage stage);
    List<Lead> findByAssignedCounselor_CounselorId(Long counselorId);
    List<Lead> findByStatus(Lead.Status status);
    List<Lead> findByPhone(String phone);
    long countBySource(Lead.Source source);
    long countByStage(Lead.Stage stage);
    long countByStatus(Lead.Status status);
    long countByAssignedCounselor_CounselorId(Long counselorId);

    @Query("SELECT l FROM Lead l WHERE " +
           "(:name IS NULL OR LOWER(l.studentName) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:phone IS NULL OR l.phone = :phone) AND " +
           "(:course IS NULL OR LOWER(l.course) LIKE LOWER(CONCAT('%', :course, '%'))) AND " +
           "(:counselorId IS NULL OR l.assignedCounselor.counselorId = :counselorId) AND " +
           "(:source IS NULL OR l.source = :source) AND " +
           "(:status IS NULL OR l.status = :status) AND " +
           "(:location IS NULL OR LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:startDate IS NULL OR l.createdDate >= :startDate) AND " +
           "(:endDate IS NULL OR l.createdDate <= :endDate)")
    List<Lead> searchLeads(String name, String phone, String course, Long counselorId, 
                          Lead.Source source, Lead.Status status, String location,
                          LocalDateTime startDate, LocalDateTime endDate);

    List<Lead> findByCreatedDateBetween(LocalDateTime start, LocalDateTime end);
}
