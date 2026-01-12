package com.example.demo.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig {

    @PostConstruct
    public void init(){
        try{
            Files.createDirectories(Paths.get("uploads/products"));
            Files.createDirectories(Paths.get("uploads/categories"));
        } catch (IOException e) {
            System.out.println("Upload directories already exist");
        }
    }
}
