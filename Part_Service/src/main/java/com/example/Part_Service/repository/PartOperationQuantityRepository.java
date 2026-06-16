package com.example.Part_Service.repository;

import com.example.Part_Service.entity.PartOperationQuantity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartOperationQuantityRepository extends JpaRepository<PartOperationQuantity, Long> {

    List<PartOperationQuantity> findByPartPartId(Long partId);

    Optional<PartOperationQuantity> findByPartPartIdAndProcessIdAndOperationId(
            Long partId,
            String processId,
            String operationId
    );

    void deleteByPartPartId(Long partId);
}
