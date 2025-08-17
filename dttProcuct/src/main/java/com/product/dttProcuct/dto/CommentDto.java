package com.product.dttProcuct.dto;


import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@RequiredArgsConstructor
public class CommentDto {

    private Long id;
    @NotNull(message = "Content cannot be null")
    private String content;
    @NotNull(message = "Creation date cannot be null")
    private LocalDateTime creationDate;
    @NotNull(message = "Author cannot be null")
    private Long authorId;
}