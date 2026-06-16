package com.example.masterservice.repository;

import com.example.masterservice.entity.Operation;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationRepository extends JpaRepository<Operation, UUID> {

    Optional<Operation> findByOperationCode(String operationCode);

    boolean existsByOperationCode(String operationCode);

    boolean existsByNameIgnoreCase(String name);
}
