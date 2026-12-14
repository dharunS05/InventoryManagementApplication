package com.Ekart.EMart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {

	@NotBlank(message = "Order status is required")
	@Pattern(regexp = "(?i)PENDING|COMPLETED|REJECTED|CANCELLED", message = "Status must be PENDING, COMPLETED, REJECTED, or CANCELLED")
	private String status;
}
