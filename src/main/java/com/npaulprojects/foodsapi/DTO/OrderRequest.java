package com.npaulprojects.foodsapi.DTO;

import com.npaulprojects.foodsapi.entity.OrderItem;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OrderRequest {
    private List<OrderItem> orderedItems;
    private String userAddress;
    private Double amount;
    private String email;
    private String phoneNumber;
    private String orderStatus;
}
