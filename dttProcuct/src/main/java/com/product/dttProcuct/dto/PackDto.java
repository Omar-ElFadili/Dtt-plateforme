package com.product.dttProcuct.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Getter
@Setter
public class PackDto {
    private Long id;
    @NotNull(message = "Name cannot be null")
    private String name;
    @NotNull(message = "Description cannot be null")
    private String description;
    @NotNull(message = "Category cannot be null")
    private double price;
    private int stockQuantity;
    private String imageUrl;
    @NotNull(message = "Created date cannot be null")
    private boolean isActive;
    @NotNull(message = "Created date cannot be null")
    private LocalDateTime createdDate;
    private List<Long> productIds;
}