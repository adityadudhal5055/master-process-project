package com.example.job_service.controller;

import com.example.job_service.dto.JobOperationRequest;
import com.example.job_service.dto.JobOperationResponse;
import com.example.job_service.dto.PartProcessFlowResponse;
import com.example.job_service.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/jobs")
@Tag(name = "Jobs", description = "Operation execution tracking APIs")
public class JobController {

	private final JobService jobService;

	public JobController(JobService jobService) {
		this.jobService = jobService;
	}

	@PostMapping("/start")
	@Operation(summary = "Start an operation")
	public JobOperationResponse startOperation(@Valid @RequestBody JobOperationRequest request) {
		return jobService.startOperation(request);
	}

	@PostMapping("/end")
	@Operation(summary = "End an operation")
	public JobOperationResponse endOperation(@Valid @RequestBody JobOperationRequest request) {
		return jobService.endOperation(request);
	}

	@GetMapping("/{partId}/process-flow")
	@Operation(summary = "Get part process flow with dynamically calculated statuses")
	public PartProcessFlowResponse getProcessFlow(@PathVariable Long partId) {
		return jobService.getProcessFlow(partId);
	}
}
