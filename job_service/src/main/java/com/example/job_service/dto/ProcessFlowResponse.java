package com.example.job_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProcessFlowResponse {

	private String processId;
	private String processName;
	private String processDescription;
	private ExecutionStatus status;
	private List<OperationFlowResponse> processFlow = new ArrayList<>();

	public String getProcessId() {
		return processId;
	}

	public void setProcessId(String processId) {
		this.processId = processId;
	}

	public String getProcessName() {
		return processName;
	}

	public void setProcessName(String processName) {
		this.processName = processName;
	}

	public String getProcessDescription() {
		return processDescription;
	}

	public void setProcessDescription(String processDescription) {
		this.processDescription = processDescription;
	}

	public ExecutionStatus getStatus() {
		return status;
	}

	public void setStatus(ExecutionStatus status) {
		this.status = status;
	}

	public List<OperationFlowResponse> getProcessFlow() {
		return processFlow;
	}

	public void setProcessFlow(List<OperationFlowResponse> processFlow) {
		this.processFlow = processFlow;
	}
}
