package com.aibookstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AiBookStoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiBookStoreApplication.class, args);
    }
}
