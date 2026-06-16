package com.example.orderservice.controller;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.dto.PartProxyResponse;
import com.example.orderservice.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Order Controller", description = "Management APIs for creating and processing orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create a new order", description = "Validates the part ID against the Part Service before saving the order to the database.")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse response = orderService.createOrder(request);

        if (response.getMessage().contains("not saved")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/available-parts")
    @Operation(summary = "Get all available parts from the Part Service",
            description = "Proxies a request to the Part Service to retrieve all active parts and IDs for order placement selection.")
    public ResponseEntity<List<PartProxyResponse>> getAvailableParts() {
        List<PartProxyResponse> parts = orderService.getAvailablePartsFromPartService();
        return ResponseEntity.ok(parts);
    }
    @DeleteMapping("/by-no/{orderNo}")
    @Operation(summary = "Delete an order by its unique Order Number String",
            description = "Deletes a record directly using the format 'ORD-XXXXXXXX' without needing a database ID.")
    public ResponseEntity<String> deleteOrderByNo(@PathVariable String orderNo) {
        String outcome = orderService.deleteOrderByOrderNo(orderNo);

        if (outcome.contains("not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(outcome);
        }

        return ResponseEntity.ok(outcome);
    }

    @GetMapping
    @Operation(summary = "Get all available orders",
            description = "Retrieves a complete list of all orders processed and saved within the Order Service.")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        List<OrderResponse> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }


}