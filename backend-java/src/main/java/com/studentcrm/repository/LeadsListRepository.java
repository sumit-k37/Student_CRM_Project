package com.studentcrm.repository;

import com.studentcrm.model.LeadsList;
import com.studentcrm.model.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeadsListRepository extends JpaRepository<LeadsList, Long> {
    List<LeadsList> findBySource(Lead.Source source);
    Optional<LeadsList> findByName(String name);
    boolean existsByName(String name);
}
