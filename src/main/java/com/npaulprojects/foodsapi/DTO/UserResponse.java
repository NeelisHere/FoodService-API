package com.npaulprojects.foodsapi.DTO;

import com.npaulprojects.foodsapi.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private String id;
    private String name;
    private String email;
    private Set<String> roles;
    public static UserResponse convert(UserEntity userEntity) {
        if (userEntity == null) return null;
        return UserResponse.builder()
                .id(userEntity.getId())
                .name(userEntity.getName())
                .email(userEntity.getEmail())
                .roles(userEntity.getRoles())
                .build();
    }
}
