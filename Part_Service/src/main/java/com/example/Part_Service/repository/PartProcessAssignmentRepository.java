package com.example.Part_Service.repository;

import com.example.Part_Service.entity.PartProcessAssignment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartProcessAssignmentRepository extends JpaRepository<PartProcessAssignment, Long> {

    List<PartProcessAssignment> findByPartPartIdOrderBySequenceNoAsc(Long partId);

    Optional<PartProcessAssignment> findByPartPartIdAndProcessId(Long partId, String processId);

    boolean existsByPartPartIdAndProcessId(Long partId, String processId);

    void deleteByPartPartId(Long partId);
}
