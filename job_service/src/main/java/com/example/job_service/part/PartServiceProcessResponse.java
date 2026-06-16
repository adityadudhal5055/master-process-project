package com.example.job_service.part;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PartServiceProcessResponse {

	private String processId;
	private String processName;
	private String processDescription;

	@JsonAlias({"processFlow", "operations"})
	private List<PartServiceOperationResponse> processFlow = new ArrayList<>();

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

	public List<PartServiceOperationResponse> getProcessFlow() {
		return processFlow;
	}

	public void setProcessFlow(List<PartServiceOperationResponse> processFlow) {
		this.processFlow = processFlow;
	}
}
