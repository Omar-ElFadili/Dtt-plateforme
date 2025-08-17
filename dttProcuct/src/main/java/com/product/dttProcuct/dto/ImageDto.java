package com.product.dttProcuct.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class ImageDto {
    private String fileName;
    private String base64Data;

    public ImageDto(String name, String base64) {
    }
}