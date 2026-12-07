package com.koda.kodastore.product.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.koda.kodastore.product.exception.ProductRuleViolationException;
import com.koda.kodastore.product.models.Product;
import com.koda.kodastore.product.models.ProductPage;
import com.koda.kodastore.product.repositories.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
    private static final int MAX_PAGE_SIZE = 100;
    private static final BigDecimal MIN_PRODUCT_PRICE = new BigDecimal("1000");
    private final ProductRepository repository;

    public Optional<Product> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("id <= 0");
        }
        return repository.findById(id);
    }

    public ProductPage findPage(long afterId, int size) {
        if (afterId < 0) {
            throw new IllegalArgumentException("Tidak boleh negativ");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        List<Product> results = repository.findAfter(afterId, size + 1);

        boolean hasMore = results.size() > size;
        List<Product> items = hasMore
                ? results.subList(0, size)
                : results;

        Long nextCursor = hasMore
                ? items.getLast().id()
                : null;

        return new ProductPage(items, nextCursor);
    }

    // CREATE
    public Product create(String name, BigDecimal price, int stock) {
        validatePrice(price);

        String normalizedName = normalizeName(name);

        return repository.create(normalizedName, price, stock);
    }

    private void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(MIN_PRODUCT_PRICE) < 0) {
            throw new ProductRuleViolationException("Minimum product price is IDR 1000");
        }
    }

    // UPDATE
    public Optional<Product> update(
            long id, String name, BigDecimal price, int stock) {
        validateId(id);
        validatePrice(price);
        Product replacement = new Product(id, normalizeName(name), price, stock);
        return repository.update(replacement);
    }

    // DELETE
    public boolean deleteById(long id) {
        validateId(id);
        return repository.deleteById(id);
    }

    private String normalizeName(String name) {
        return name == null
                ? null
                : name.strip();
    }

    private void validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Product ID <= 0");
        }
    }
}
