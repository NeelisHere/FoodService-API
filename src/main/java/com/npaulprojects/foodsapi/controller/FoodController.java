package com.npaulprojects.foodsapi.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.npaulprojects.foodsapi.DTO.FoodRequest;
import com.npaulprojects.foodsapi.DTO.FoodResponse;
import com.npaulprojects.foodsapi.exception.GlobalException;
import com.npaulprojects.foodsapi.service.FoodService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.logging.Logger;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/api/foods")
@EnableMethodSecurity
public class FoodController {
    private final FoodService foodService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FoodResponse> addFood(
            @RequestPart("food") String foodRequestString,
            @RequestPart("image") MultipartFile file
    ) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            FoodRequest foodRequest = mapper.readValue(foodRequestString, FoodRequest.class);
            return ResponseEntity.ok(foodService.addFood(foodRequest, file));
        } catch (JsonProcessingException e) {
            throw new GlobalException("Invalid JSON format!", HttpStatus.BAD_REQUEST);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping(value = "/{foodId}")
    public ResponseEntity<String> deleteFoodById(@PathVariable String foodId) {
        foodService.deleteFoodById(foodId);
        return ResponseEntity.ok("food deleted successfully!");
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FoodResponse>> getFoods() {
        return ResponseEntity.ok(foodService.getFoods());
    }

    @GetMapping("/{foodId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FoodResponse> getFoodById(@PathVariable String foodId) {
        return ResponseEntity.ok(foodService.getFoodById(foodId));
    }
}
