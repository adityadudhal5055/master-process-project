package com.example.orderservice.dto;

import lombok.Data;

@Data
public class PartProxyResponse {
    private Long partId;
    private String partNo;
    private String partName;
    private String partType;
    private String partDescription;
}