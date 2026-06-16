package com.example.masterservice.repository;

import com.example.masterservice.entity.ManufacturingProcess;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManufacturingProcessRepository extends JpaRepository<ManufacturingProcess, UUID> {

    Optional<ManufacturingProcess> findByProcessId(String processId);

    boolean existsByProcessId(String processId);
}
