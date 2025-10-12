package com.polypfe03.Product_service.service;

import com.polypfe03.Product_service.dto.ProductRequest;
import com.polypfe03.Product_service.dto.ProductResponse;
import com.polypfe03.Product_service.entity.Product;
import com.polypfe03.Product_service.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<ProductResponse> getAllProducts(int page, int size, String category, String search) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products;
        if (category != null || search != null) {
            products = productRepository.findByFilters(category, search, pageable);
        } else {
            products = productRepository.findAll(pageable);
        }
        return products.map(this::convertToResponse);
    }

    public ProductResponse getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return convertToResponse(product);
    }

    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product(request.getName(), request.getDescription(), request.getPrice(), request.getCategory(), request.getImageUrl());
        product = productRepository.save(product);
        return convertToResponse(product);
    }

    public ProductResponse updateProduct(UUID id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());
        product = productRepository.save(product);
        return convertToResponse(product);
    }

    public void deleteProduct(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);
    }

    public List<String> getCategories() {
        return productRepository.findDistinctCategories();
    }

    private ProductResponse convertToResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getImageUrl(),
                product.getCreatedAt()
        );
    }
}