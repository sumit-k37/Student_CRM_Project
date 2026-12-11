package com.studentcrm.service;

import com.studentcrm.model.Counselor;
import com.studentcrm.model.Lead;
import com.studentcrm.repository.CounselorRepository;
import com.studentcrm.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CounselorService implements UserDetailsService {

    @Autowired
    private CounselorRepository counselorRepository;

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Counselor> counselor = counselorRepository.findByUsername(username);
        if (counselor.isEmpty()) {
            throw new UsernameNotFoundException("Counselor not found: " + username);
        }

        return new User(counselor.get().getUsername(), counselor.get().getPassword(),
                       new ArrayList<>());
    }

    public List<Counselor> getAllCounselors() {
        return counselorRepository.findAll();
    }

    public Optional<Counselor> getCounselorById(Long id) {
        return counselorRepository.findById(id);
    }

    public Optional<Counselor> getCounselorByUsername(String username) {
        return counselorRepository.findByUsername(username);
    }

    public Counselor addCounselor(Counselor counselor) {
        counselor.setPassword(passwordEncoder.encode(counselor.getPassword()));
        return counselorRepository.save(counselor);
    }

    public Counselor updateCounselor(Long id, Counselor counselorDetails) {
        Optional<Counselor> optionalCounselor = counselorRepository.findById(id);
        if (optionalCounselor.isPresent()) {
            Counselor counselor = optionalCounselor.get();
            counselor.setName(counselorDetails.getName());
            counselor.setEmail(counselorDetails.getEmail());
            counselor.setPhone(counselorDetails.getPhone());
            counselor.setStatus(counselorDetails.getStatus());
            return counselorRepository.save(counselor);
        }
        return null;
    }

    public boolean deleteCounselor(Long id) {
        if (counselorRepository.existsById(id)) {
            // Unassign leads from this counselor
            List<Lead> assignedLeads = leadRepository.findByAssignedCounselor_CounselorId(id);
            for (Lead lead : assignedLeads) {
                lead.setAssignedCounselor(null);
                leadRepository.save(lead);
            }
            counselorRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public void updateAssignedLeadsCount(Long counselorId) {
        Optional<Counselor> counselor = counselorRepository.findById(counselorId);
        if (counselor.isPresent()) {
            long count = leadRepository.findByAssignedCounselor_CounselorId(counselorId).size();
            counselor.get().setAssignedLeadsCount((int) count);
            counselorRepository.save(counselor.get());
        }
    }

    public String getRoleByUsername(String username) {
        Optional<Counselor> counselor = counselorRepository.findByUsername(username);
        return counselor.map(Counselor::getRole).orElse(null);
    }
}
