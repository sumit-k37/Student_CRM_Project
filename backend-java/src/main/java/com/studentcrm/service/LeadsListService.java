package com.studentcrm.service;

import com.studentcrm.model.LeadsList;
import com.studentcrm.model.Lead;
import com.studentcrm.repository.LeadsListRepository;
import com.studentcrm.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LeadsListService {

    @Autowired
    private LeadsListRepository leadsListRepository;

    @Autowired
    private LeadRepository leadRepository;

    public List<LeadsList> getAllLists() {
        return leadsListRepository.findAll();
    }

    public Optional<LeadsList> getListById(Long id) {
        return leadsListRepository.findById(id);
    }

    public LeadsList createList(LeadsList leadsList) {
        leadsList.setUpdatedDate(LocalDateTime.now());
        return leadsListRepository.save(leadsList);
    }

    public LeadsList updateList(Long id, LeadsList listDetails) {
        Optional<LeadsList> optionalList = leadsListRepository.findById(id);
        if (optionalList.isPresent()) {
            LeadsList leadsList = optionalList.get();
            leadsList.setName(listDetails.getName());
            leadsList.setSource(listDetails.getSource());
            leadsList.setDescription(listDetails.getDescription());
            leadsList.setUpdatedDate(LocalDateTime.now());
            return leadsListRepository.save(leadsList);
        }
        return null;
    }

    public boolean deleteList(Long id) {
        if (leadsListRepository.existsById(id)) {
            leadsListRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public void updateTotalLeads(Long listId) {
        Optional<LeadsList> optionalList = leadsListRepository.findById(listId);
        if (optionalList.isPresent()) {
            LeadsList leadsList = optionalList.get();
            long count = leadRepository.countBySource(leadsList.getSource());
            leadsList.setTotalLeads((int) count);
            leadsListRepository.save(leadsList);
        }
    }

    public List<LeadsList> getListsBySource(Lead.Source source) {
        return leadsListRepository.findBySource(source);
    }
}
