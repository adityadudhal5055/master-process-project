package com.example.masterservice.repository;

import com.example.masterservice.entity.ProcessOperationMapping;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProcessOperationMappingRepository extends JpaRepository<ProcessOperationMapping, UUID> {

    @Query("""
            select mapping
            from ProcessOperationMapping mapping
            join fetch mapping.operation
            left join fetch mapping.parentOperation
            where mapping.process.processId = :processId
            order by mapping.sequenceNo asc
            """)
    List<ProcessOperationMapping> findTreeByProcessId(@Param("processId") String processId);

    Optional<ProcessOperationMapping> findByProcessProcessIdAndNodeId(String processId, String nodeId);

    boolean existsByProcessProcessIdAndOperationOperationCode(String processId, String operationCode);

    boolean existsByProcessProcessIdAndParentOperationIsNullAndSequenceNo(String processId, Integer sequenceNo);

    boolean existsByProcessProcessIdAndParentOperationIsNullAndOperationOperationCode(String processId, String operationCode);

    boolean existsByProcessProcessIdAndParentOperationIdAndSequenceNo(
            String processId,
            UUID parentOperationId,
            Integer sequenceNo
    );

    boolean existsByProcessProcessIdAndParentOperationIdAndOperationOperationCode(
            String processId,
            UUID parentOperationId,
            String operationCode
    );
}
