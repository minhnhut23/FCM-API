package com.project.fcm.form_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.project.fcm.form_service.clients")
public class FormServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FormServiceApplication.class, args);
    }
}
