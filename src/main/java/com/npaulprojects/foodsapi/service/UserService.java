package com.npaulprojects.foodsapi.service;

import com.mongodb.DuplicateKeyException;
import com.npaulprojects.foodsapi.DTO.LoginRequest;
import com.npaulprojects.foodsapi.DTO.LoginResponse;
import com.npaulprojects.foodsapi.DTO.UserRequest;
import com.npaulprojects.foodsapi.DTO.UserResponse;
import com.npaulprojects.foodsapi.entity.CartEntity;
import com.npaulprojects.foodsapi.entity.UserEntity;
import com.npaulprojects.foodsapi.exception.GlobalException;
import com.npaulprojects.foodsapi.repository.CartRepository;
import com.npaulprojects.foodsapi.repository.UserRepository;
import com.npaulprojects.foodsapi.utils.JwtUtils;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsServiceImpl userDetailsService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public UserResponse register(UserRequest userRequest) {
        UserEntity userEntity = UserEntity.builder()
                .name(userRequest.getName())
                .email(userRequest.getEmail())
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .roles(userRequest.getRoles())
                .build();
        try {
            UserEntity savedUser = userRepository.save(userEntity);
            UserResponse userResponse = UserResponse.convert(savedUser);
            cartRepository.save(CartEntity.builder().userId(userResponse.getId()).items(new HashMap<>()).build());
            return userResponse;
        } catch (Exception e) {
            throw new GlobalException("Email already exists!", HttpStatus.CONFLICT);
        }
    }

    public LoginResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        UserDetails user = userDetailsService.loadUserByUsername(loginRequest.getEmail());
        String token = jwtUtils.generateToken(user);
        return LoginResponse.builder()
                .email(user.getUsername())
                .token(token)
                .roles(user.getAuthorities().stream().map(GrantedAuthority::toString).collect(Collectors.toSet()))
                .build();
    }
}
