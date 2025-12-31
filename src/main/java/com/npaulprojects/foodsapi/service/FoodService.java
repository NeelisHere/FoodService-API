package com.npaulprojects.foodsapi.service;

import com.npaulprojects.foodsapi.DTO.FoodRequest;
import com.npaulprojects.foodsapi.DTO.FoodResponse;
import com.npaulprojects.foodsapi.entity.FoodEntity;
import com.npaulprojects.foodsapi.exception.GlobalException;
import com.npaulprojects.foodsapi.repository.FoodRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@Data
public class FoodService {
    private final S3Client s3Client;
    private final FoodRepository foodRepository;
    @Value("${aws.s3.bucket.name}")
    private String bucket_name;

    public String uploadFile(MultipartFile file) {
        try {
            String file_name = file.getOriginalFilename();
            if (file.isEmpty() || file_name == null) throw new IOException();

            String file_extension = file_name.substring(file_name.lastIndexOf(".") + 1);
            String key = String.format("%s.%s", UUID.randomUUID(), file_extension);
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucket_name)
                    .key(key)
                    .acl("public-read")
                    .contentType(file.getContentType())
                    .build();
            PutObjectResponse response = s3Client.putObject(
                    putObjectRequest,
                    RequestBody.fromBytes(file.getBytes())
            );
            if (response.sdkHttpResponse().isSuccessful()) {
                return "https://"
                        + bucket_name
                        + ".s3."
                        + s3Client.serviceClientConfiguration().region().id()
                        + ".amazonaws.com/" + key;
            } else throw new IOException();
        } catch (IOException e) {
            throw new GlobalException("An error occurred while uploading the file!", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public boolean deleteFile(String filename) {
        s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket_name).key(filename).build());
        return true;
    }

    @CacheEvict(value = "foods", allEntries = true)
    public FoodResponse addFood(FoodRequest foodRequest, MultipartFile file) {
        String image_url = uploadFile(file);
        FoodEntity foodEntity = FoodEntity.builder()
                .name(foodRequest.getName())
                .description(foodRequest.getDescription())
                .imageUrl(image_url)
                .price(foodRequest.getPrice())
                .category(foodRequest.getCategory())
                .build();
        return FoodResponse.convert(foodRepository.save(foodEntity));
    }

    @Cacheable(value = "foods")
    public List<FoodResponse> getFoods() {
        return foodRepository.findAll().stream().map(FoodResponse::convert).toList();
    }

    @Cacheable(value = "foods", key = "#foodId")
    public FoodResponse getFoodById(String foodId) {
        FoodEntity foodEntity = foodRepository.findById(foodId).orElseThrow(
                () -> new GlobalException("Food not found!", HttpStatus.NOT_FOUND)
        );
        return FoodResponse.convert(foodEntity);
    }

    @CacheEvict(value = "foods", allEntries = true)
    public void deleteFoodById(String foodId) {
        FoodEntity foodEntity = foodRepository.findById(foodId).orElseThrow(
                () -> new GlobalException("Food not found!", HttpStatus.NOT_FOUND)
        );
        String filename = foodEntity.getImageUrl().substring(foodEntity.getImageUrl().lastIndexOf("/") + 1);
        boolean isFileDeleted = deleteFile(filename);
        if (isFileDeleted) {
            foodRepository.deleteById(foodId);
        }
    }
}
