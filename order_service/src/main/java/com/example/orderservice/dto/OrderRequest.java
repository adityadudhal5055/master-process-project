package com.example.orderservice.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequest {
    @NotBlank(message = "Order name is required")
    private String orderName;

    private String orderDescription;

    @NotNull(message = "Part ID is required")
    private Long partId;
}