package com.ecommerce.product.repository;

import com.ecommerce.product.model.Product;
import com.ecommerce.product.model.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findBySkuAndDeletedFalse(String sku);
    Page<Product> findByDeletedFalseAndStatus(ProductStatus status, Pageable pageable);

    @Query("""
        SELECT p FROM Product p WHERE p.deleted = false
        AND (:category IS NULL OR p.category = :category)
        AND (:minPrice IS NULL OR p.price >= :minPrice)
        AND (:maxPrice IS NULL OR p.price <= :maxPrice)
        AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%',:search,'%'))
             OR LOWER(p.description) LIKE LOWER(CONCAT('%',:search,'%')))
        """)
    Page<Product> findWithFilters(String category, BigDecimal minPrice, BigDecimal maxPrice,
                                   String search, Pageable pageable);
}
