package com.product.dttProcuct.service;

import com.product.dttProcuct.dto.ProductDto;
import com.product.dttProcuct.exception.ProductNotFoundException;
import com.product.dttProcuct.mapper.ProductMapper;
import com.product.dttProcuct.model.Product;
import com.product.dttProcuct.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public Optional<ProductDto> createProcuct(ProductDto productDto) {
        try {
            Product product = productMapper.toEntity(productDto);
            Date now = new Date();
            product.setCreatedAt(now);
            product.setUpdatedAt(now);
            Product savedProduct = productRepository.save(product);
            log.info("Produit créé avec succès : id={}", savedProduct.getId());
            return Optional.of(productMapper.toDto(savedProduct));
        } catch (Exception e) {
            log.error("Erreur lors de la création du produit", e);
            return Optional.empty();
        }
    }

    public Optional<ProductDto> getProductById(Long id) {
        return productRepository.findById(id)
                .map(productMapper::toDto)
                .or(() -> {
                    log.warn("Produit non trouvé avec l'id {}", id);
                    return Optional.empty();
                });
    }

    public Page<ProductDto> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(productMapper::toDto);
    }

    public Optional<ProductDto> updateProduct(Long id, ProductDto productDto) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    // Mise à jour des champs (sauf id, createdAt)
                    existingProduct.setName(productDto.getName());
                    existingProduct.setDescription(productDto.getDescription());
                    existingProduct.setPrice(productDto.getPrice());
                    existingProduct.setCategory(productDto.getCategory());
                    existingProduct.setStockQuantity(productDto.getStockQuantity());
                    existingProduct.setImageUrl(productDto.getImageUrl());
                    existingProduct.setActive(productDto.isActive());
                    existingProduct.setVariety(productDto.getVariety());
                    existingProduct.setUpdatedAt(new Date());

                    Product updatedProduct = productRepository.save(existingProduct);
                    log.info("Produit mis à jour avec succès : id={}", id);
                    return productMapper.toDto(updatedProduct);
                })
                .or(() -> {
                    log.warn("Produit non trouvé pour mise à jour, id={}", id);
                    return Optional.empty();
                });
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Produit non trouvé pour suppression, id={}", id);
                    return new ProductNotFoundException("Produit non trouvé avec id: " + id);
                });

        productRepository.delete(product);
        log.info("Produit supprimé avec succès, id={}", id);
    }
}
