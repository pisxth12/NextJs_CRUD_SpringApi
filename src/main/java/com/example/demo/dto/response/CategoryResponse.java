package com.example.demo.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CategoryResponse {
    private Long id;
    private String name;
    private String description;
    private String status;
    private String imageUrl;
    private LocalDateTime createAt;
    private LocalDateTime updatedAt;
    private Integer productCount;
}
