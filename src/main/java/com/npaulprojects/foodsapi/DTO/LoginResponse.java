package com.npaulprojects.foodsapi.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Getter
@AllArgsConstructor
@Builder
public class LoginResponse {
    @Email(message = "Wrong email format!")
    private String email;

    @NotBlank(message = "Invalid token!")
    private String token;

    private Set<String> roles;
}
