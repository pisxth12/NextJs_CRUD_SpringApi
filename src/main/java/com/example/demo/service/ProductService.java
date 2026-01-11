package com.example.demo.service;

import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    //CREATE
    public ProductResponse create(ProductRequest request){
        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setStatus(request.getStatus());

        Product saved = productRepository.save(product);
        return toResponse(saved);
    }


    //GEt all product
    public List<ProductResponse> getAllProducts(){
        return productRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    //Get by id
    public ProductResponse getProductById(Long id){
        Product product = productRepository.findById(id).orElseThrow(()-> new RuntimeException("Product not found!"));
        return toResponse(product);
    }

    //Update
    public ProductResponse update(Long id , ProductRequest request){
        Product product = productRepository.findById(id).orElseThrow(()-> new RuntimeException("Product not found"));

        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setStatus(request.getStatus());

        Product update = productRepository.save(product);
        return toResponse(update);
    }

    public void delete(Long id){
        if(!productRepository.existsById(id)){
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);
    }

    public List<ProductResponse> getByStatus(String status){
        return productRepository.findByStatus(status).stream().map(this::toResponse).collect(Collectors.toList());
    }

    private ProductResponse toResponse(Product product){
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setPrice(product.getPrice());
        response.setStatus(product.getStatus());
        return response;
    }
}
