package com.airuchat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.airuchat.model") // Quét các entity trong package model
@EnableJpaRepositories(basePackages = "com.airuchat.repository") // Quét các repository
public class AiruChatApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiruChatApplication.class, args);
	}
}