package com.example.orderservice.entity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String orderNo;

    @Column(nullable = false, length = 150)
    private String orderName;

    @Column(length = 1000)
    private String orderDescription;

    @Column(nullable = false)
    private Long partId; // Links to the Part Service
}