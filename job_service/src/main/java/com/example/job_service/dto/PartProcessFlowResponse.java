package com.example.job_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PartProcessFlowResponse {

	private Long partId;
	private String partNo;
	private String partName;
	private String partType;
	private String partDescription;
	private ExecutionStatus status;
	private List<ProcessFlowResponse> processes = new ArrayList<>();

	public Long getPartId() {
		return partId;
	}

	public void setPartId(Long partId) {
		this.partId = partId;
	}

	public String getPartNo() {
		return partNo;
	}

	public void setPartNo(String partNo) {
		this.partNo = partNo;
	}

	public String getPartName() {
		return partName;
	}

	public void setPartName(String partName) {
		this.partName = partName;
	}

	public String getPartType() {
		return partType;
	}

	public void setPartType(String partType) {
		this.partType = partType;
	}

	public String getPartDescription() {
		return partDescription;
	}

	public void setPartDescription(String partDescription) {
		this.partDescription = partDescription;
	}

	public ExecutionStatus getStatus() {
		return status;
	}

	public void setStatus(ExecutionStatus status) {
		this.status = status;
	}

	public List<ProcessFlowResponse> getProcesses() {
		return processes;
	}

	public void setProcesses(List<ProcessFlowResponse> processes) {
		this.processes = processes;
	}
}
