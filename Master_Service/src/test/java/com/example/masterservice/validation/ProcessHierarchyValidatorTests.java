package com.example.masterservice.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.masterservice.dto.OperationDTO;
import com.example.masterservice.enums.DependencyType;
import com.example.masterservice.enums.ExecutionType;
import com.example.masterservice.exception.CircularDependencyException;
import com.example.masterservice.exception.DuplicateOperationException;
import com.example.masterservice.exception.DuplicateSequenceException;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProcessHierarchyValidatorTests {

    private final ProcessHierarchyValidator validator = new ProcessHierarchyValidator();

    @Test
    void acceptsValidNestedHierarchy() {
        OperationDTO packaging = operation("Packaging", 1,
                operation("ABC", 1, operation("XYZ", 1)),
                operation("DEF", 2)
        );

        assertDoesNotThrow(() -> validator.validate(List.of(packaging)));
    }

    @Test
    void rejectsDuplicateSequenceAtSameLevel() {
        List<OperationDTO> operations = List.of(
                operation("Cutting", 1),
                operation("Blending", 1)
        );

        assertThrows(DuplicateSequenceException.class, () -> validator.validate(operations));
    }

    @Test
    void rejectsDuplicateOperationUnderSameParent() {
        OperationDTO packaging = operation("Packaging", 1,
                operation("ABC", 1),
                operation("ABC", 2)
        );

        assertThrows(DuplicateOperationException.class, () -> validator.validate(List.of(packaging)));
    }

    @Test
    void rejectsCircularDependencyInHierarchyPath() {
        OperationDTO operationA = operation("A", 1,
                operation("B", 1,
                        operation("C", 1,
                                operation("A", 1)
                        )
                )
        );

        assertThrows(CircularDependencyException.class, () -> validator.validate(List.of(operationA)));
    }

    private OperationDTO operation(String name, int sequenceNo, OperationDTO... children) {
        return OperationDTO.builder()
                .name(name)
                .description(name + " description")
                .sequenceNo(sequenceNo)
                .executionType(ExecutionType.SEQUENTIAL)
                .dependencyType(DependencyType.PREVIOUS)
                .children(List.of(children))
                .build();
    }
}
