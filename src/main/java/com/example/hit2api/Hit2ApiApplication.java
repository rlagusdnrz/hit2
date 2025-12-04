package com.example.hit2api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.example.hit2api")
@EnableJpaRepositories(basePackages = "com.example.hit2api.repository")
@EnableFeignClients
public class Hit2ApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(Hit2ApiApplication.class, args);
    }

}
