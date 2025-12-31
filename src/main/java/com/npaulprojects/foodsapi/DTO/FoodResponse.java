package com.npaulprojects.foodsapi.DTO;

import com.npaulprojects.foodsapi.entity.FoodEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FoodResponse {
    private String id;
    private String name;
    private String description;
    private String imageUrl;
    private Double price;
    private String category;

    public static FoodResponse convert(FoodEntity foodEntity) {
        if (foodEntity == null) return null;
        return FoodResponse.builder()
                .id(foodEntity.getId())
                .name(foodEntity.getName())
                .description(foodEntity.getDescription())
                .imageUrl(foodEntity.getImageUrl())
                .price(foodEntity.getPrice())
                .category(foodEntity.getCategory())
                .build();
    }
}
