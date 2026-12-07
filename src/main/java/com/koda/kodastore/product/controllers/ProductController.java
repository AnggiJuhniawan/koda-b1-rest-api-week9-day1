package com.koda.kodastore.product.controllers;

import java.net.URI;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodastore.product.dtos.ProductPageResponse;
import com.koda.kodastore.product.dtos.ProductResponse;
import com.koda.kodastore.product.dtos.SaveProductRequest;
import com.koda.kodastore.product.exception.ProductRuleViolationException;
import com.koda.kodastore.product.services.ProductService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = Objects.requireNonNull(service);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(
            @PathVariable long id) {
        // var product = service.findById(id);
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }
        // var response = ProductResponse.from(product.get());
        // return ResponseEntity.ok(
        // response);
        return ResponseEntity.of(
                service.findById(id)
                        .map(ProductResponse::from));
    }

    @GetMapping()
    public ResponseEntity<ProductPageResponse> findPage(
            @RequestParam(name = "afterId", defaultValue = "0") @PositiveOrZero long afterId,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size) {
        var page = service.findPage(afterId, size);
        var response = ProductPageResponse.from(page);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(
            @Valid @RequestBody SaveProductRequest request) {
        var product = service.create(
                request.name(),
                request.price(),
                request.stock());
        URI location = UriComponentsBuilder
                .fromPath("/api/v1/products/{id}")
                .buildAndExpand(product.id())
                .toUri();
        return ResponseEntity.created(location)
                .body(ProductResponse.from(product));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @PathVariable("id") @Positive long id,
            @Valid @RequestBody SaveProductRequest request) {

        return ResponseEntity.of(
                service.update(id, request.name(), request.price(), request.stock())
                        .map(ProductResponse::from));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") @Positive long id) {
        boolean deleted = service.deleteById(id);

        return deleted
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @ExceptionHandler(ProductRuleViolationException.class)
    public ResponseEntity<Map<String, String>> handleBusinessRule(ProductRuleViolationException e) {
        return ResponseEntity
                .status(422)
                .body(Map.of("message", e.getMessage()));
    }

    // @GetMapping
    // public ResponseEntity<ProductPage> findPage(@RequestParam(required = false,
    // defaultValue = "0") Long cursor,
    // @RequestParam(name = "size", defaultValue = "10") int limit) {
    // if (limit <= 0 || limit > 100) {
    // return ResponseEntity.badRequest().build();
    // }
    // if (cursor != null && cursor < 0) {
    // throw new IllegalArgumentException("tidak boleh negative");
    // }
    // return ResponseEntity.ok(service.findPage(cursor, limit));
    // }

}
