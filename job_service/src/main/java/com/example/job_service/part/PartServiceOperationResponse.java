package com.example.job_service.part;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PartServiceOperationResponse {

	private String operationId;
	private String operationName;
	private String operationDescription;
	private String executionType;

	@JsonAlias({"children", "childOperations", "subOperations"})
	private List<PartServiceOperationResponse> children = new ArrayList<>();

	public String getOperationId() {
		return operationId;
	}

	public void setOperationId(String operationId) {
		this.operationId = operationId;
	}

	public String getOperationName() {
		return operationName;
	}

	public void setOperationName(String operationName) {
		this.operationName = operationName;
	}

	public String getOperationDescription() {
		return operationDescription;
	}

	public void setOperationDescription(String operationDescription) {
		this.operationDescription = operationDescription;
	}

	public String getExecutionType() {
		return executionType;
	}

	public void setExecutionType(String executionType) {
		this.executionType = executionType;
	}

	public List<PartServiceOperationResponse> getChildren() {
		return children;
	}

	public void setChildren(List<PartServiceOperationResponse> children) {
		this.children = children;
	}
}
