package com.npaulprojects.foodsapi.repository;

import com.npaulprojects.foodsapi.entity.CartEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends MongoRepository<CartEntity, String> {
    CartEntity findByUserId(String userId);
    void deleteByUserId(String userId);
}
