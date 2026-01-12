package com.example.demo.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class CategoryRequest {
    @NotBlank(message = "Category name is reqired")
    private String name;

    private String description;

    private String status = "ACTIVE";

    private MultipartFile image;

}
