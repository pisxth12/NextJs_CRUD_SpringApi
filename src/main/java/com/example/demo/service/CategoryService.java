package com.example.demo.service;

import com.example.demo.dto.request.CategoryRequest;
import com.example.demo.dto.response.CategoryResponse;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Category;
import com.example.demo.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final FileStorageService fileStorageService;

    public CategoryResponse create(CategoryRequest request){
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setStatus(request.getStatus());

        //Handle image upload
        if(request.getImage() != null && !request.getImage().isEmpty()){
            String imageUrl = fileStorageService.storeFile(request.getImage(), "categories");
            category.setImageUrl(imageUrl);
        }
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    public CategoryResponse getCategoryById(Long id){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return toResponse(category);
    }

    //READ ALL
    public List<CategoryResponse> getAllCategories(){
        return categoryRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    //UPDATE
    public CategoryResponse updateCategory(Long id, CategoryRequest request){
        Category category = categoryRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Category not found"));
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setStatus(request.getStatus());

        //Handle image upload
        if(request.getImage() != null && !request.getImage().isEmpty()){
            //Delete old image
            if(category.getImageUrl() != null){
                fileStorageService.deleteFile(category.getImageUrl());
            }
            String imageUrl = fileStorageService.storeFile(request.getImage(), "categories");
            category.setImageUrl(imageUrl);
        }
        Category updated = categoryRepository.save(category);
        return toResponse(updated);
    }

    public void deleteCategory(Long id){
        Category category = categoryRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Product not found"));

        //Delete image
        if(category.getImageUrl() != null){
            fileStorageService.deleteFile(category.getImageUrl());
        }
        categoryRepository.delete(category);
    }

    private CategoryResponse toResponse(Category category){
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setStatus(category.getStatus());
        response.setImageUrl(category.getImageUrl());
        response.setCreateAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());

        Long productCount = categoryRepository.countProductsByCategoryId(category.getId());
        response.setProductCount(productCount != null ? productCount.intValue() : 0);
        return response;
    }

}
