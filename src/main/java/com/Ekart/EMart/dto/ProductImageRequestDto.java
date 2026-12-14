package com.Ekart.EMart.dto;

import jakarta.validation.constraints.NotBlank;

public class ProductImageRequestDto {
	@NotBlank(message = "Image url is mandatory")
    private String url;

    public ProductImageRequestDto() {
    }

    public ProductImageRequestDto(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
