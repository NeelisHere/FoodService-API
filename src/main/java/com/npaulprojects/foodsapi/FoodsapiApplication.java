package com.npaulprojects.foodsapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class FoodsapiApplication {

	public static void main(String[] args) {
		SpringApplication.run(FoodsapiApplication.class, args);
	}

}
