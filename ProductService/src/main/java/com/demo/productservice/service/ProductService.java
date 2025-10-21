package com.demo.productservice.service;

import com.demo.productservice.dto.ProductEvent;
import com.demo.productservice.dto.ProductRequest;
import com.demo.productservice.dto.ProductResponse;
import com.demo.productservice.model.Product;
import com.demo.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;
    private final KafkaTemplate<String, ProductEvent> kafkaTemplate;
    
    // Mock data - sẽ thay thế bằng MongoDB thật sau này
    private final List<Product> mockProducts = List.of(
        new Product("1", "Laptop Dell XPS 13", "High-performance laptop for professionals", 
                   new BigDecimal("1500.00"), 10, LocalDateTime.now(), LocalDateTime.now()),
        new Product("2", "iPhone 15 Pro", "Latest iPhone with advanced features", 
                   new BigDecimal("1200.00"), 25, LocalDateTime.now(), LocalDateTime.now()),
        new Product("3", "Samsung Galaxy S24", "Premium Android smartphone", 
                   new BigDecimal("1000.00"), 15, LocalDateTime.now(), LocalDateTime.now())
    );
    
    public List<ProductResponse> getAllProducts() {
        log.info("Getting all products");
        return mockProducts.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public ProductResponse getProductById(String id) {
        log.info("Getting product by id: {}", id);
        Optional<Product> productOpt = mockProducts.stream()
            .filter(p -> p.getId().equals(id))
            .findFirst();
            
        if (productOpt.isEmpty()) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        
        return convertToResponse(productOpt.get());
    }
    
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Creating product: {}", request.getName());
        
        // Kiểm tra tên sản phẩm đã tồn tại chưa
        if (mockProducts.stream().anyMatch(p -> p.getName().equals(request.getName()))) {
            throw new RuntimeException("Product name already exists");
        }
        
        Product product = new Product();
        product.setId(UUID.randomUUID().toString());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        
        mockProducts.add(product);
        
        // Publish event to Kafka
        publishProductEvent("CREATED", product);
        
        log.info("Product created successfully: {}", product.getName());
        return convertToResponse(product);
    }
    
    public ProductResponse updateProduct(String id, ProductRequest request) {
        log.info("Updating product: {}", id);
        
        Optional<Product> productOpt = mockProducts.stream()
            .filter(p -> p.getId().equals(id))
            .findFirst();
            
        if (productOpt.isEmpty()) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        
        Product product = productOpt.get();
        
        // Kiểm tra tên sản phẩm đã tồn tại chưa (trừ sản phẩm hiện tại)
        if (mockProducts.stream().anyMatch(p -> !p.getId().equals(id) && p.getName().equals(request.getName()))) {
            throw new RuntimeException("Product name already exists");
        }
        
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setUpdatedAt(LocalDateTime.now());
        
        // Publish event to Kafka
        publishProductEvent("UPDATED", product);
        
        log.info("Product updated successfully: {}", product.getName());
        return convertToResponse(product);
    }
    
    public void deleteProduct(String id) {
        log.info("Deleting product: {}", id);
        
        Optional<Product> productOpt = mockProducts.stream()
            .filter(p -> p.getId().equals(id))
            .findFirst();
            
        if (productOpt.isEmpty()) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        
        Product product = productOpt.get();
        
        // Publish event to Kafka before deletion
        publishProductEvent("DELETED", product);
        
        boolean removed = mockProducts.removeIf(p -> p.getId().equals(id));
        
        if (!removed) {
            throw new RuntimeException("Failed to delete product with id: " + id);
        }
        
        log.info("Product deleted successfully: {}", id);
    }
    
    private void publishProductEvent(String eventType, Product product) {
        try {
            ProductEvent event = new ProductEvent(
                eventType,
                product.getId(),
                product.getName(),
                LocalDateTime.now().toString()
            );
            
            kafkaTemplate.send("product-events", event);
            log.info("Published {} event for product: {}", eventType, product.getName());
        } catch (Exception e) {
            log.error("Failed to publish {} event for product {}: {}", eventType, product.getName(), e.getMessage());
        }
    }
    
    private ProductResponse convertToResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice(),
            product.getQuantity(),
            product.getCreatedAt().toString(),
            product.getUpdatedAt().toString()
        );
    }
}
