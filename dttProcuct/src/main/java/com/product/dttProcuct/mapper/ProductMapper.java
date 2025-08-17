package com.product.dttProcuct.mapper;

import com.product.dttProcuct.dto.ProductDto;
import com.product.dttProcuct.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    // Mapper DTO → Entity
    public static Product toEntity(ProductDto dto) {
        if (dto == null) {
            return null;
        }

        Product product = new Product();
        // Comme l'id de l'entité est généré, on ne le mappe que si besoin
        try {
            if (dto.getId() != null) {
                product.setId(Long.valueOf(dto.getId()));
            }
        } catch (NumberFormatException e) {
            // ignore si l'id du DTO n'est pas convertible
        }

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(dto.getCategory());
        product.setStockQuantity(dto.getStockQuantity());
        product.setImageUrl(dto.getImageUrl());
        product.setCreatedAt(dto.getCreatedAt());
        product.setUpdatedAt(dto.getUpdatedAt());
        product.setActive(dto.isActive());
        product.setVariety(dto.getVariety());

        return product;
    }

    // Mapper Entity → DTO
    public ProductDto toDto(Product entity) {
        if (entity == null) {
            return null;
        }

        return ProductDto.builder()
                .id(entity.getId() != null ? entity.getId().toString() : null)
                .name(entity.getName())
                .description(entity.getDescription())
                .price(entity.getPrice())
                .category(entity.getCategory())
                .stockQuantity(entity.getStockQuantity())
                .imageUrl(entity.getImageUrl())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .isActive(entity.isActive())
                .variety(entity.getVariety())
                .build();
    }
}
