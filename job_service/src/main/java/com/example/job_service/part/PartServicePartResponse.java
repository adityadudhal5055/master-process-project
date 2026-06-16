package com.example.job_service.part;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PartServicePartResponse {

	private Long partId;
	private String partNo;
	private String partName;
	private String partType;
	private String partDescription;

	@JsonAlias({"processes", "processList"})
	private List<PartServiceProcessResponse> processes = new ArrayList<>();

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

	public List<PartServiceProcessResponse> getProcesses() {
		return processes;
	}

	public void setProcesses(List<PartServiceProcessResponse> processes) {
		this.processes = processes;
	}
}
