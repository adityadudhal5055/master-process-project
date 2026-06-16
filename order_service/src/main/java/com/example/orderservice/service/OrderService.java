package com.example.orderservice.service;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.dto.PartProxyResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final WebClient partServiceWebClient;

    /**
     * Handles business logic for creating an order after validating part availability.
     */
    public OrderResponse createOrder(OrderRequest request) {

        // 1. Verify Part existence via Part Service lightweight boolean endpoint
        boolean isPartAvailable = verifyPartExists(request.getPartId());

        if (!isPartAvailable) {
            // Part not found or Part Service unreachable, reject order
            return OrderResponse.builder()
                    .message("Order not saved. Part ID " + request.getPartId() + " is not available in the system.")
                    .build();
        }

        // 2. Generate unique internal Order Number
        String generatedOrderNo = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // 3. Map to Entity and Save
        Order order = Order.builder()
                .orderNo(generatedOrderNo)
                .orderName(request.getOrderName())
                .orderDescription(request.getOrderDescription())
                .partId(request.getPartId())
                .build();

        Order savedOrder = orderRepository.save(order);

        // 4. Return Success Response
        return OrderResponse.builder()
                .message("Order saved successfully!")
                .orderNo(savedOrder.getOrderNo())
                .orderName(savedOrder.getOrderName())
                .orderDescription(savedOrder.getOrderDescription())
                .partId(savedOrder.getPartId())
                .build();
    }

    /**
     * Communicates synchronously with the Part Service to check existence.
     */
    private boolean verifyPartExists(Long partId) {
        try {
            // Call GET http://localhost:9091/parts/{id}/exists
            Boolean exists = partServiceWebClient.get()
                    .uri("/parts/" + partId + "/exists")
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block(); // Blocks synchronously to await the boolean validation response

            return exists != null && exists;
        } catch (Exception e) {
            // Catches connection timeouts, service down errors, or any bad gateways gracefully
            System.err.println("Error communicating with Part Service: " + e.getMessage());
            return false;
        }
    }

    public List<PartProxyResponse> getAvailablePartsFromPartService() {
        try {
            // Call GET http://localhost:9091/parts
            return partServiceWebClient.get()
                    .uri("/parts")
                    .retrieve()
                    .bodyToFlux(PartProxyResponse.class) // Reads JSON array element by element
                    .collectList()                      // Collects them into a List
                    .block();                           // Blocks synchronously to return the data
        } catch (Exception e) {
            System.err.println("Error fetching parts list from Part Service: " + e.getMessage());
            // Return an empty list or throw a custom exception if the service is down
            return Collections.emptyList();
        }
    }

    @Transactional
    public String deleteOrderByOrderNo(String orderNo) {
        // 1. Check if the order number exists
        if (!orderRepository.existsByOrderNo(orderNo)) {
            return "Order not found with Order No: " + orderNo;
        }

        // 2. Perform the deletion
        orderRepository.deleteByOrderNo(orderNo);
        return "Order " + orderNo + " has been deleted successfully!";
    }
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(order -> OrderResponse.builder()
                        .message("Order retrieved successfully!")
                        .orderNo(order.getOrderNo())
                        .orderName(order.getOrderName())
                        .orderDescription(order.getOrderDescription())
                        .partId(order.getPartId())
                        .build())
                .toList();
    }
}