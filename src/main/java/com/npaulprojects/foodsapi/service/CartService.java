package com.npaulprojects.foodsapi.service;

import com.npaulprojects.foodsapi.DTO.CartRequest;
import com.npaulprojects.foodsapi.DTO.CartResponse;
import com.npaulprojects.foodsapi.entity.CartEntity;
import com.npaulprojects.foodsapi.entity.UserEntity;
import com.npaulprojects.foodsapi.exception.GlobalException;
import com.npaulprojects.foodsapi.repository.CartRepository;
import com.npaulprojects.foodsapi.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@AllArgsConstructor
public class CartService {
    private final UserRepository userRepository;
    private final CartRepository cartRepository;

    @CacheEvict(value = "cart", allEntries = true)
    public CartResponse addToCart(String email, CartRequest cartRequest) {
        UserEntity user = userRepository.findByEmail(email).orElseThrow(
                () -> new GlobalException("No records found!", HttpStatus.NOT_FOUND)
        );
        CartEntity cart = cartRepository.findByUserId(user.getId());

        String foodId = cartRequest.getFoodId();
        Integer foodQty = cartRequest.getFoodQuantity();

        Map<String, Integer> items = cart.getItems();
        Integer currentFoodQty = items.getOrDefault(foodId, 0);
        if (currentFoodQty == 0) throw new GlobalException("Item is no longer there in the cart!", HttpStatus.NOT_FOUND);
        items.put(foodId, currentFoodQty + foodQty);
        cart.setItems(items);
        cartRepository.save(cart);
        return CartResponse.builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .items(cart.getItems())
                .build();
    }

    @CacheEvict(value = "cart", allEntries = true)
    public CartResponse deleteFromCart(String email, CartRequest cartRequest) {
        cartRequest.setFoodQuantity(-1);
        return addToCart(email, cartRequest);
    }

    @Cacheable(value = "cart", key = "#email")
    public CartResponse getCart(String email) {
        UserEntity user = userRepository.findByEmail(email).orElseThrow(
                () -> new GlobalException("No records found!", HttpStatus.NOT_FOUND)
        );
        CartEntity cart = cartRepository.findByUserId(user.getId());
        return CartResponse.builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .items(cart.getItems())
                .build();
    }
}
