package com.example.Part_Service.repository;

import com.example.Part_Service.entity.Part;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartRepository extends JpaRepository<Part, Long> {

    boolean existsByPartNo(String partNo);

    boolean existsByPartNoAndPartIdNot(String partNo, Long partId);
}
