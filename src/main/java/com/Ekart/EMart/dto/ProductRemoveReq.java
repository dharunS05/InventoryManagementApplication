package com.Ekart.EMart.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductRemoveReq {
	@NotNull
	private Long productId;
}
