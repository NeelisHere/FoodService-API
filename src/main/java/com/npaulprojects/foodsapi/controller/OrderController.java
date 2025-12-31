package com.npaulprojects.foodsapi.controller;

import com.npaulprojects.foodsapi.DTO.OrderRequest;
import com.npaulprojects.foodsapi.DTO.OrderResponse;
import com.npaulprojects.foodsapi.service.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@AllArgsConstructor
@EnableMethodSecurity
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest orderRequest, Principal principal) {
        OrderResponse orderResponse = orderService.createOrder(orderRequest, principal.getName());
        return ResponseEntity.ok(orderResponse);
    }

    @PostMapping("/verify")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> verifyOrder(@RequestBody Map<String, String> paymentData) {
        String status = "Paid";
        orderService.verifyOrder(paymentData, status);
        return ResponseEntity.ok("Order verified successfully!");
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OrderResponse>> getOrdersForLoggedInUser(Principal principal) {
        List<OrderResponse> orders = orderService.getOrdersForLoggedInUser(principal.getName());
        return ResponseEntity.ok(orders);
    }

    @DeleteMapping("/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> removeOrder(@PathVariable String orderId) {
        orderService.removeOrder(orderId);
        return ResponseEntity.ok("Order deleted successfully!");
    }

    @GetMapping("/all")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OrderResponse>> getOrdersOfAllUsers() {
        List<OrderResponse> orders = orderService.getOrdersOfAllUsers();
        return ResponseEntity.ok(orders);
    }

    @PatchMapping("/status/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable String orderId, @RequestParam String status) {
        OrderResponse orderResponse = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok(orderResponse);
    }

}
