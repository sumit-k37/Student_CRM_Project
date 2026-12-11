package com.studentcrm.service;

import com.studentcrm.model.Lead;
import com.studentcrm.model.Counselor;
import com.studentcrm.repository.LeadRepository;
import com.studentcrm.repository.CounselorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LeadService {

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private CounselorRepository counselorRepository;

    @Autowired
    private CounselorService counselorService;

    @Autowired
    private ActivityLogService activityLogService;

    public List<Lead> getAllLeads() {
        return leadRepository.findAll();
    }

    public Optional<Lead> getLeadById(Long id) {
        return leadRepository.findById(id);
    }

    public Lead addLead(Lead lead, String user) {
        lead.setUpdatedDate(LocalDateTime.now());
        Lead savedLead = leadRepository.save(lead);
        try {
            if (activityLogService != null) {
                activityLogService.logActivity(savedLead, "Enquiry Created", user, "New lead created for " + lead.getStudentName());
            }
        } catch (Exception e) {
            System.out.println("Warning: Failed to log activity: " + e.getMessage());
        }
        return savedLead;
    }

    public List<Lead> addLeads(List<Lead> leads) {
        for (Lead lead : leads) {
            lead.setUpdatedDate(LocalDateTime.now());
        }
        return leadRepository.saveAll(leads);
    }

    public Lead updateLead(Long id, Lead leadDetails, String user) {
        Optional<Lead> optionalLead = leadRepository.findById(id);
        if (optionalLead.isPresent()) {
            Lead lead = optionalLead.get();
            Lead.Status oldStatus = lead.getStatus();
            
            lead.setStudentName(leadDetails.getStudentName());
            lead.setPhone(leadDetails.getPhone());
            lead.setEmail(leadDetails.getEmail());
            lead.setCollegeName(leadDetails.getCollegeName());
            lead.setUniversity(leadDetails.getUniversity());
            lead.setQualification(leadDetails.getQualification());
            lead.setLocation(leadDetails.getLocation());
            lead.setCourse(leadDetails.getCourse());
            lead.setSource(leadDetails.getSource());
            lead.setStatus(leadDetails.getStatus());
            lead.setStage(leadDetails.getStage());
            lead.setUpdatedDate(LocalDateTime.now());
            
            Lead savedLead = leadRepository.save(lead);
            
            // Log status change if status changed
            if (oldStatus != leadDetails.getStatus()) {
                activityLogService.logActivity(savedLead, "Status Changed", user, 
                    "Status changed from " + oldStatus + " to " + leadDetails.getStatus());
            }
            
            return savedLead;
        }
        return null;
    }

    public Lead updateLeadStatus(Long id, Lead.Status newStatus, String user) {
        Optional<Lead> optionalLead = leadRepository.findById(id);
        if (optionalLead.isPresent()) {
            Lead lead = optionalLead.get();
            Lead.Status oldStatus = lead.getStatus();
            lead.setStatus(newStatus);
            lead.setUpdatedDate(LocalDateTime.now());
            
            Lead savedLead = leadRepository.save(lead);
            
            // Log status change
            activityLogService.logActivity(savedLead, "Status Updated", user, 
                "Status changed from " + oldStatus + " to " + newStatus);
            
            return savedLead;
        }
        return null;
    }

    public boolean deleteLead(Long id) {
        if (leadRepository.existsById(id)) {
            leadRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Lead assignLeadToCounselor(Long leadId, Long counselorId, String user) {
        Optional<Lead> optionalLead = leadRepository.findById(leadId);
        Optional<Counselor> optionalCounselor = counselorRepository.findById(counselorId);

        if (optionalLead.isPresent() && optionalCounselor.isPresent()) {
            Lead lead = optionalLead.get();
            Counselor counselor = optionalCounselor.get();
            lead.setAssignedCounselor(counselor);
            lead.setUpdatedDate(LocalDateTime.now());
            Lead savedLead = leadRepository.save(lead);

            // Update counselor's assigned leads count
            counselorService.updateAssignedLeadsCount(counselorId);

            // Log assignment
            activityLogService.logActivity(savedLead, "Lead Assigned", user, 
                "Lead assigned to counselor " + counselor.getName());

            return savedLead;
        }
        return null;
    }

    public Lead assignLeadRoundRobin(Long leadId, String user) {
        List<Counselor> counselors = counselorRepository.findAll();
        if (counselors.isEmpty()) {
            return null;
        }

        // Find counselor with least assigned leads
        Counselor leastLoadedCounselor = counselors.get(0);
        int minLeads = Integer.MAX_VALUE;

        for (Counselor counselor : counselors) {
            long leadCount = leadRepository.countByAssignedCounselor_CounselorId(counselor.getCounselorId());
            if (leadCount < minLeads) {
                minLeads = (int) leadCount;
                leastLoadedCounselor = counselor;
            }
        }

        return assignLeadToCounselor(leadId, leastLoadedCounselor.getCounselorId(), user);
    }

    public List<Lead> checkDuplicateLeads(String phone) {
        return leadRepository.findByPhone(phone);
    }

    public List<Lead> searchLeads(String name, String phone, String course, Long counselorId, 
                                  Lead.Source source, Lead.Status status, String location,
                                  LocalDateTime startDate, LocalDateTime endDate) {
        return leadRepository.searchLeads(name, phone, course, counselorId, source, status, location, startDate, endDate);
    }

    public List<Lead> getLeadsBySource(Lead.Source source) {
        return leadRepository.findBySource(source);
    }

    public List<Lead> getLeadsByStage(Lead.Stage stage) {
        return leadRepository.findByStage(stage);
    }

    public List<Lead> getLeadsByCounselor(Long counselorId) {
        return leadRepository.findByAssignedCounselor_CounselorId(counselorId);
    }

    public List<Lead> getLeadsByDateRange(LocalDateTime start, LocalDateTime end) {
        return leadRepository.findByCreatedDateBetween(start, end);
    }

    public long getTotalLeadsCount() {
        return leadRepository.count();
    }

    public long getLeadsCountBySource(Lead.Source source) {
        return leadRepository.countBySource(source);
    }

    public long getLeadsCountByStage(Lead.Stage stage) {
        return leadRepository.countByStage(stage);
    }

    public long getLeadsCountByStatus(Lead.Status status) {
        return leadRepository.countByStatus(status);
    }

    public long getLeadsCountByCounselor(Long counselorId) {
        return leadRepository.countByAssignedCounselor_CounselorId(counselorId);
    }
}
