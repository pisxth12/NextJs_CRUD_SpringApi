package com.example.demo.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ProductRequest {
    @NotBlank(message = "Product name required")
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private Double price;

    @Min(value = 0 , message = "Stock quantity cannot be negative")
    private Integer stockQuantity = 0;

    @Pattern(regexp = "ACTIVE|INACTIVE|OUT_OF_STOCK", message = "Status must be ACTIVE , INACTIVE , or OUT_OF_STOCK")
    private String status = "ACTIVE";

    @NotNull(message = "Category id is required")
    private Long categoryId;

    private MultipartFile image;



}
