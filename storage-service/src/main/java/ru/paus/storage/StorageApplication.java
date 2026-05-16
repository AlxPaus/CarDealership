package ru.paus.storage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"ru.paus.storage", "ru.paus.common"})
@EntityScan(basePackages = {"ru.paus.storage", "ru.paus.common"})
@EnableJpaRepositories(basePackages = {"ru.paus.storage", "ru.paus.common"})
public class StorageApplication {
    public static void main(String[] args) {
        SpringApplication.run(StorageApplication.class, args);
    }
}