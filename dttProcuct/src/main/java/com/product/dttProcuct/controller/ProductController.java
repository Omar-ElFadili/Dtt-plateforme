package com.product.dttProcuct.controller;

import com.product.dttProcuct.dto.ProductDto;
import com.product.dttProcuct.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductDto> saveProduct(@RequestBody ProductDto productDto) {
        if (productDto == null || productDto.getName() == null) {
            return ResponseEntity.badRequest().build();
        }

        Optional<ProductDto> savedProduct = productService.createProcuct(productDto);
        return savedProduct.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public Optional<ProductDto> getProductById(@PathVariable Integer id) {
        if (id == null || id < 0) {
            throw new IllegalArgumentException("Invalid product ID: " + id);
        }
        return productService.getProductById(Long.valueOf(id));
    }

    @GetMapping
    public Page<ProductDto> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return productService.getAllProducts(PageRequest.of(page, size));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @RequestBody ProductDto productDto) {
        if (id == null || id < 0 || productDto == null) {
            return ResponseEntity.badRequest().build();
        }

        Optional<ProductDto> updatedProduct = productService.updateProduct(id, productDto);
        return updatedProduct.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if (id == null || id < 0) {
            return ResponseEntity.badRequest().build();
        }

        try {
            productService.deleteProduct(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}