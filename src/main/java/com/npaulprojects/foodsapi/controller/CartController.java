package com.npaulprojects.foodsapi.controller;

import com.npaulprojects.foodsapi.DTO.CartRequest;
import com.npaulprojects.foodsapi.DTO.CartResponse;
import com.npaulprojects.foodsapi.service.CartService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@AllArgsConstructor
@RequestMapping("/api/cart")
@EnableMethodSecurity
public class CartController {
    private final CartService cartService;

    @PostMapping("/add")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CartResponse> addToCart(@RequestBody CartRequest cartRequest, Principal principal) {
        CartResponse cartResponse = cartService.addToCart(principal.getName(), cartRequest);
        return ResponseEntity.ok(cartResponse);
    }

    @PostMapping("/delete")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CartResponse> deleteFromCart(@RequestBody CartRequest cartRequest, Principal principal) {
        CartResponse cartResponse = cartService.deleteFromCart(principal.getName(), cartRequest);
        return ResponseEntity.ok(cartResponse);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CartResponse> getCart(Principal principal) {
        CartResponse cartResponse = cartService.getCart(principal.getName());
        return ResponseEntity.ok(cartResponse);
    }

}
