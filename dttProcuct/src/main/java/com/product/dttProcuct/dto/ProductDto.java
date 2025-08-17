package com.product.dttProcuct.dto;

import com.product.dttProcuct.enums.Category;
import com.product.dttProcuct.enums.Variety;
import jakarta.validation.constraints.*;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDto {

    private String id; // généralement généré, donc pas de validation ici

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String name;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @PositiveOrZero(message = "Le prix doit être positif ou nul")
    private double price;

    @NotNull(message = "La catégorie est obligatoire")
    private Category category;

    @Min(value = 0, message = "La quantité en stock doit être au minimum 0")
    private int stockQuantity;

    @Size(max = 255, message = "L'URL de l'image ne doit pas dépasser 255 caractères")
    private String imageUrl;

    private Date createdAt;
    private Date updatedAt;

    private boolean isActive;

    @NotNull(message = "La variété est obligatoire")
    private Variety variety;
}
