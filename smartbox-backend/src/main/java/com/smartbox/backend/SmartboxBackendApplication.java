package com.smartbox.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartboxBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartboxBackendApplication.class, args);
    }
}