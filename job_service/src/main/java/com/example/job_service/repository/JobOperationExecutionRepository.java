package com.example.job_service.repository;

import com.example.job_service.entity.JobOperationExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobOperationExecutionRepository extends JpaRepository<JobOperationExecution, Long> {

	Optional<JobOperationExecution> findByPartIdAndProcessIdAndOperationId(Long partId, String processId, String operationId);

	List<JobOperationExecution> findByPartId(Long partId);
}
