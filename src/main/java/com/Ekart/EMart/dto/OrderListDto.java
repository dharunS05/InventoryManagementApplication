package com.Ekart.EMart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class OrderListDto {
	@NotNull
	@Positive
	@Min(value = 1)
	private Integer quantity;
	
	@NotNull
	private Long productId;
}
