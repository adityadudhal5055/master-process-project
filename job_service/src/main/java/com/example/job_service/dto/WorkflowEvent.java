package com.example.job_service.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WorkflowEvent {

    private String actor;

    private String eventType;

    private Long jobId;

    private Long partId;

    private String processId;

    private String operationId;

    private String message;

    private LocalDateTime time;
}