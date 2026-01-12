package com.example.demo.service;

import com.example.demo.dto.request.ProductRequest;
import com.example.demo.dto.response.CategoryResponse;
import com.example.demo.dto.response.ProductResponse;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Category;
import com.example.demo.model.Product;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@Service

public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private FileStorageService fileStorageService;


    public ProductResponse createProduct(ProductRequest request){
        Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow(()-> new ResourceNotFoundException("Category not found"));
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setStatus(request.getStatus());
        product.setCategory(category);

        //Handld image upload
        if(request.getImage() != null && !request.getImage().isEmpty()){
            String imageUrl = fileStorageService.storeFile(request.getImage(), "products");
            product.setImageUrl(imageUrl);
        }

        Product saved = productRepository.save(product);
        return toResponse(saved);
    }
    //READ BY ID
    public ProductResponse getProductById(Long id){
        Product product =  productRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Product not found"));

        return toResponse(product);
    }

    //READ ALL
    public List<ProductResponse> getAllProduct(){
        return productRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    //UPDATE
    public ProductResponse updateProduct(Long id , ProductRequest request){
        Product product = productRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Product not found"));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStatus(request.getStatus());
        product.setStockQuantity(request.getStockQuantity());

        if(!product.getCategory().getId().equals(request.getCategoryId())){
            Category category = categoryRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Category not found"));
            product.setCategory(category);
        }

        //Handle Image upload
        if(request.getImage() != null && !request.getImage().isEmpty()){
            //Delete old image
            if(product.getImageUrl() != null){
                fileStorageService.deleteFile(product.getImageUrl());
            }
            String imageUrl = fileStorageService.storeFile(request.getImage(), "products");
            product.setImageUrl(imageUrl);
        }
        Product updated = productRepository.save(product);
        return toResponse(updated);
    }

    //DELTE
    public void delete(Long id){
        Product product = productRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("product not found"));

        //Delete Image
        if(product.getImageUrl() != null){
            fileStorageService.deleteFile(product.getImageUrl());
        }
        productRepository.delete(product);
    }

    //READ BY CATEGORY
    public List<ProductResponse> getProductsByCategory(Long categoryId){
        return productRepository.findByCategoryId(categoryId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    private ProductResponse toResponse(Product product){
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStockQuantity(product.getStockQuantity());
        response.setStatus(product.getStatus());
        response.setImageUrl(product.getImageUrl());
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());

        if(product.getCategory() != null){
            CategoryResponse categoryResponse = new CategoryResponse();
            categoryResponse.setId(product.getCategory().getId());
            categoryResponse.setName(product.getCategory().getName());
            categoryResponse.setDescription(product.getCategory().getDescription());
            categoryResponse.setStatus(product.getCategory().getStatus());
            categoryResponse.setImageUrl(product.getCategory().getImageUrl());
            categoryResponse.setCreateAt(product.getCategory().getCreatedAt());
            categoryResponse.setUpdatedAt(product.getCategory().getUpdatedAt());
            Long productCount = categoryRepository.countProductsByCategoryId(product.getCategory().getId());
            categoryResponse.setProductCount(productCount != null ? productCount.intValue(): 0);
            response.setCategory(categoryResponse);
        }
        return response;
    }

}
