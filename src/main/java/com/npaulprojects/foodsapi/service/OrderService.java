package com.npaulprojects.foodsapi.service;

import com.npaulprojects.foodsapi.DTO.OrderRequest;
import com.npaulprojects.foodsapi.DTO.OrderResponse;
import com.npaulprojects.foodsapi.entity.OrderEntity;
import com.npaulprojects.foodsapi.entity.UserEntity;
import com.npaulprojects.foodsapi.repository.CartRepository;
import com.npaulprojects.foodsapi.repository.OrderRepository;
import com.npaulprojects.foodsapi.repository.UserRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    @Value("${razorpay.key}")
    private String RAZORPAY_KEY;
    @Value("${razorpay.secret}")
    private String RAZORPAY_SECRET;

    public static OrderResponse convertOrderEntityToOrderResponse(OrderEntity order) {

        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .userAddress(order.getUserAddress())
                .phoneNumber(order.getPhoneNumber())
                .email(order.getEmail())
                .amount(order.getAmount())
                .paymentStatus(order.getPaymentStatus())
                .razorpayOrderId(order.getRazorpayOrderId())
                .orderStatus(order.getOrderStatus())
                .orderedItems(order.getOrderedItems())
                .build();
    }

    @CacheEvict(value = "orders", allEntries = true)
    public OrderResponse createOrder(OrderRequest orderRequest, String loggedInUserEmail) {
        UserEntity loggedInUser = userRepository.findByEmail(loggedInUserEmail).orElseThrow(
                () -> new UsernameNotFoundException("No records found!")
        );
        try {
            RazorpayClient razorpayClient = new RazorpayClient(RAZORPAY_KEY, RAZORPAY_SECRET);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("amount", orderRequest.getAmount());
            jsonObject.put("currency", "INR");
            jsonObject.put("payment_capture", 1);
            Order razorpayOrder = razorpayClient.orders.create(jsonObject);

            OrderEntity newOrder = OrderEntity.builder()
                    .userId(loggedInUser.getId())
                    .userAddress(orderRequest.getUserAddress())
                    .phoneNumber(orderRequest.getPhoneNumber())
                    .email(orderRequest.getEmail())
                    .orderedItems(orderRequest.getOrderedItems())
                    .amount(orderRequest.getAmount())
                    .paymentStatus(razorpayOrder.get("status"))
                    .razorpayOrderId(razorpayOrder.get("id"))
                    .orderStatus(orderRequest.getOrderStatus())
                    .build();
            newOrder = orderRepository.save(newOrder);
            return convertOrderEntityToOrderResponse(newOrder);
        } catch (RazorpayException e) {
            throw new RuntimeException(e);
        }
    }

    @CacheEvict(value = "orders", allEntries = true)
    public void verifyOrder(Map<String, String> orderRequest, String status) {
        String razorpayOrderId = orderRequest.get("razorpay_order_id");
        OrderEntity order = orderRepository.findByRazorpayOrderId(razorpayOrderId).orElseThrow(
                () -> new RuntimeException("Order not found!")
        );
        order.setPaymentStatus(status);
        order.setRazorpaySignature(orderRequest.get("razorpay_signature"));
        order.setRazorpayPaymentId(orderRequest.get("razorpay_payment_id"));
        orderRepository.save(order);
        if (status.equalsIgnoreCase("paid")) {
            cartRepository.deleteByUserId(order.getUserId());
        }
    }

    @Cacheable(value = "orders", key = "#loggedInUserEmail")
    public List<OrderResponse> getOrdersForLoggedInUser(String loggedInUserEmail) {
        UserEntity loggedInUser = userRepository.findByEmail(loggedInUserEmail).orElseThrow(
                () -> new UsernameNotFoundException("No records found!")
        );
        String loggedInUserId = loggedInUser.getId();
        List<OrderEntity> orders = orderRepository.findByUserId(loggedInUserId);
        return orders.stream().map(OrderService::convertOrderEntityToOrderResponse).toList();
    }

    @CacheEvict(value = "orders", allEntries = true)
    public void removeOrder(String orderId) {
        orderRepository.deleteById(orderId);
    }

    @Cacheable(value = "orders")
    public List<OrderResponse> getOrdersOfAllUsers() {
        return orderRepository.findAll()
                .stream()
                .map(OrderService::convertOrderEntityToOrderResponse)
                .toList();
    }

    @CacheEvict(value = "orders", allEntries = true)
    public OrderResponse updateOrderStatus(String orderId, String status) {
        OrderEntity order = orderRepository.findById(orderId).orElseThrow(
                () -> new RuntimeException("Order not found!")
        );
        order.setOrderStatus(status);
        OrderEntity savedOrder = orderRepository.save(order);
        return convertOrderEntityToOrderResponse(savedOrder);
    }
}
