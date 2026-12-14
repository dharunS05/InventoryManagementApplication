package com.Ekart.EMart.dto;

import lombok.Data;

@Data
public class ProductReviewResponseDto {
	private Long reviewId;
    private Long productId;
    private String productName;
    private String comment;
    private Double rating;
}
