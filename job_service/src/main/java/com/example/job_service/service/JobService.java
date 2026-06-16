package com.example.job_service.service;

import com.example.job_service.dto.JobOperationRequest;
import com.example.job_service.dto.JobOperationResponse;
import com.example.job_service.dto.PartProcessFlowResponse;

public interface JobService {

	JobOperationResponse startOperation(JobOperationRequest request);

	JobOperationResponse endOperation(JobOperationRequest request);

	PartProcessFlowResponse getProcessFlow(Long partId);
}
