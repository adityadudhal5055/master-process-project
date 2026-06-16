package com.example.masterservice.service;

import com.example.masterservice.dto.OperationMasterDTO;
import com.example.masterservice.entity.Operation;
import com.example.masterservice.exception.OperationAlreadyExistsException;
import com.example.masterservice.exception.OperationNotFoundException;
import com.example.masterservice.repository.OperationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OperationService {

    private final OperationRepository operationRepository;

    @Transactional
    public OperationMasterDTO create(OperationMasterDTO request) {
        if (operationRepository.existsByNameIgnoreCase(request.getName())) {
            throw new OperationAlreadyExistsException(request.getName());
        }

        Operation operation = Operation.builder()
                .operationCode(generateOperationCode())
                .name(request.getName())
                .description(request.getDescription())
                .build();

        return toDto(operationRepository.save(operation));
    }

    @Transactional(readOnly = true)
    public Operation findByCode(String operationCode) {
        return operationRepository.findByOperationCode(operationCode)
                .orElseThrow(() -> new OperationNotFoundException(operationCode));
    }

    private OperationMasterDTO toDto(Operation operation) {
        return OperationMasterDTO.builder()
                .id(operation.getOperationCode())
                .name(operation.getName())
                .description(operation.getDescription())
                .build();
    }

    private String generateOperationCode() {
        String code;
        do {
            code = "op-%03d".formatted(nextOperationNumber());
        } while (operationRepository.existsByOperationCode(code));
        return code;
    }

    private int nextOperationNumber() {
        return operationRepository.findAll().stream()
                .map(Operation::getOperationCode)
                .filter(code -> code != null && code.matches("op-\\d{3}"))
                .mapToInt(code -> Integer.parseInt(code.substring(3)))
                .max()
                .orElse(0) + 1;
    }
}
