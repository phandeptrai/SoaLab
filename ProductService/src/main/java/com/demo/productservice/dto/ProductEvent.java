package com.demo.productservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductEvent {
    private String eventType; // CREATED, UPDATED, DELETED
    private String productId;
    private String productName;
    private String timestamp;
}
