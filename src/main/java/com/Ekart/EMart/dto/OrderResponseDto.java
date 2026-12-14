package com.Ekart.EMart.dto;





import java.math.BigDecimal;

import lombok.Data;

@Data
public class OrderResponseDto {
	
	private String referenceId;
	private String status;
	private BigDecimal totalItemPrice;
	private BigDecimal taxPrice;
	private BigDecimal totalAmount;
	
	
}
