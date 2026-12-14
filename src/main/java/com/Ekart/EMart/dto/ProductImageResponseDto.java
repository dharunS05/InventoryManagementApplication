package com.Ekart.EMart.dto;

import lombok.Data;

@Data
public class ProductImageResponseDto {
	 private Long imageId;
	    private Long productId;
	    private String publicId;
	    private String url;
}
