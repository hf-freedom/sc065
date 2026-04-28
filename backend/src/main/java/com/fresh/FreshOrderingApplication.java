package com.fresh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FreshOrderingApplication {
    public static void main(String[] args) {
        SpringApplication.run(FreshOrderingApplication.class, args);
    }
}
