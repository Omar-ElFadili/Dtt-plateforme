package com.product.dttProcuct.mapper;

import com.product.dttProcuct.dto.PackDto;
import com.product.dttProcuct.model.Pack;
import com.product.dttProcuct.model.Product;
import com.product.dttProcuct.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PackMapper {

    private final ProductRepository productRepository;

    // Convertir entity -> DTO
    public PackDto toDto(Pack pack) {
        if (pack == null) {
            return null;
        }
        PackDto dto = new PackDto();
        dto.setId(pack.getId());
        dto.setName(pack.getName());
        dto.setDescription(pack.getDescription());
        dto.setPrice(pack.getPrice());
        dto.setStockQuantity(pack.getStockQuantity());
        dto.setImageUrl(pack.getImageUrl());
        dto.setActive(pack.isActive());
        dto.setCreatedDate(pack.getCreatedDate());

        if (pack.getProducts() != null) {
            List<Long> productIds = pack.getProducts().stream()
                    .map(Product::getId)
                    .collect(Collectors.toList());
            dto.setProductIds(productIds);
        }
        return dto;
    }

    // Convertir DTO -> entity
    public Pack toEntity(PackDto dto) {
        if (dto == null) {
            return null;
        }
        Pack pack = new Pack();
        pack.setId(dto.getId());
        pack.setName(dto.getName());
        pack.setDescription(dto.getDescription());
        pack.setPrice(dto.getPrice());
        pack.setStockQuantity(dto.getStockQuantity());
        pack.setImageUrl(dto.getImageUrl());
        pack.setActive(dto.isActive());
        pack.setCreatedDate(dto.getCreatedDate());

        if (dto.getProductIds() != null) {
            List<Product> products = dto.getProductIds().stream()
                    .map(id -> productRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id)))
                    .collect(Collectors.toList());
            pack.setProducts(products);
        }
        return pack;
    }
}
