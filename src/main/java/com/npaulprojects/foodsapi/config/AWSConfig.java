package com.npaulprojects.foodsapi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class AWSConfig {
    @Value("${aws.access.key}")
    private String aws_access_key;
    @Value("${aws.secret.key}")
    private String aws_secret_key;
    @Value("${aws.region}")
    private String aws_region;

    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
                .region(Region.of(aws_region))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(aws_access_key, aws_secret_key)))
                .build();
    }
}
