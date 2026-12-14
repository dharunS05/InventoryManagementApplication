package com.Ekart.EMart.dto;

import jakarta.validation.constraints.NotBlank;

public class ProductImageUpdateDto {
	 @NotBlank(message = "Image url is mandatory")
	    private String url;

	    public ProductImageUpdateDto() {
	    }

	    public String getUrl() {
	        return url;
	    }

	    public void setUrl(String url) {
	        this.url = url;
	    }
}
