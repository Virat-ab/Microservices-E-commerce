package com.ecommerce.product.service;

import com.ecommerce.product.model.Product;
import com.ecommerce.product.model.ProductStatus;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Cacheable(value = "products", key = "#id")
    @Transactional(readOnly = true)
    public Product getById(UUID id) {
        return productRepository.findById(id)
            .filter(p -> !p.isDeleted())
            .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND",
                "Product not found: " + id));
    }

    @Transactional(readOnly = true)
    public Page<Product> search(String category, BigDecimal minPrice,
                                 BigDecimal maxPrice, String search, Pageable pageable) {
        return productRepository.findWithFilters(category, minPrice, maxPrice, search, pageable);
    }

    @Transactional
    public Product create(Product product) {
        if (productRepository.findBySkuAndDeletedFalse(product.getSku()).isPresent()) {
            throw new BusinessException("DUPLICATE_SKU", "SKU already exists: " + product.getSku());
        }
        Product saved = productRepository.save(product);
        kafkaTemplate.send("product-events", saved.getId().toString(),
            Map.of("eventType", "ProductCreated", "productId", saved.getId().toString(),
                   "name", saved.getName(), "price", saved.getPrice()));
        log.info("Product created: {}", saved.getId());
        return saved;
    }

    @CacheEvict(value = "products", key = "#id")
    @Transactional
    public Product update(UUID id, Product updates) {
        Product existing = getById(id);
        existing.setName(updates.getName());
        existing.setDescription(updates.getDescription());
        existing.setPrice(updates.getPrice());
        existing.setCategory(updates.getCategory());
        existing.setImageUrl(updates.getImageUrl());
        Product saved = productRepository.save(existing);
        kafkaTemplate.send("product-events", saved.getId().toString(),
            Map.of("eventType", "ProductUpdated", "productId", saved.getId().toString()));
        return saved;
    }

    @CacheEvict(value = "products", key = "#id")
    @Transactional
    public void delete(UUID id) {
        Product product = getById(id);
        product.setDeleted(true);
        product.setStatus(ProductStatus.DISCONTINUED);
        productRepository.save(product);
        log.info("Product soft-deleted: {}", id);
    }
}
