package com.example.e_commerce_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartDto {
    private String id;
    private LocalDateTime createdAt;
    private List<CartItemDto> items;
    private BigDecimal totalPrice;
}
