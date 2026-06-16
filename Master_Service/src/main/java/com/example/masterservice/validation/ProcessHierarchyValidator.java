package com.example.masterservice.validation;

import com.example.masterservice.dto.OperationDTO;
import com.example.masterservice.exception.CircularDependencyException;
import com.example.masterservice.exception.DuplicateOperationException;
import com.example.masterservice.exception.DuplicateSequenceException;
import com.example.masterservice.exception.ValidationException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ProcessHierarchyValidator {

    public void validate(List<OperationDTO> operations) {
        validateLevel(childrenOrEmpty(operations), "ROOT", new HashSet<>());
    }

    private void validateLevel(List<OperationDTO> operations, String parentName, Set<String> hierarchyPath) {
        Set<Integer> sequenceNumbers = new HashSet<>();
        Set<String> operationKeys = new HashSet<>();

        for (OperationDTO operation : operations) {
            if (operation.getSequenceNo() == null) {
                throw new ValidationException("Sequence number is mandatory.");
            }

            if (!sequenceNumbers.add(operation.getSequenceNo())) {
                throw new DuplicateSequenceException();
            }

            String operationKey = operationKey(operation);
            if (!operationKeys.add(operationKey)) {
                throw new DuplicateOperationException(operation.getName(), parentName);
            }

            if (hierarchyPath.contains(operationKey)) {
                throw new CircularDependencyException(operation.getName());
            }

            Set<String> childPath = new HashSet<>(hierarchyPath);
            childPath.add(operationKey);
            validateLevel(childrenOrEmpty(operation.getChildren()), operation.getName(), childPath);
        }
    }

    private List<OperationDTO> childrenOrEmpty(List<OperationDTO> operations) {
        return operations == null ? List.of() : operations;
    }

    private String operationKey(OperationDTO operation) {
        if (operation.getId() != null && !operation.getId().isBlank()) {
            return operation.getId().trim().toUpperCase(Locale.ROOT);
        }
        if (operation.getName() == null || operation.getName().isBlank()) {
            throw new ValidationException("Operation name is mandatory.");
        }
        return operation.getName().trim().toUpperCase(Locale.ROOT);
    }
}
