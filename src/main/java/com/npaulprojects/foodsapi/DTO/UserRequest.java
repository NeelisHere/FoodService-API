package com.npaulprojects.foodsapi.DTO;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {
    @NotBlank(message = "Username cannot be blank!")
    private String name;

    @Email(message = "Wrong email format!")
    private String email;

    @NotBlank(message = "Password is required!")
    @Size(min = 5, max = 14, message = "Password must be between 5 and 14 characters")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!])[A-Za-z\\d@#$%^&+=!]{5,14}$",
        message = "Password must contain at least one uppercase, one lowercase, one digit, and one special character!"
    )
    private String password;
    @NotNull
    private Set<String> roles;
}
