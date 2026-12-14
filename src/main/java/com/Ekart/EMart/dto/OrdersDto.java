package com.Ekart.EMart.dto;

import java.math.BigDecimal;
import java.util.ArrayList;

import java.util.List;



import lombok.Data;

@Data
public class OrdersDto {
	private String referenceId;
	private List<OrderItemDto> orderlist = new ArrayList<OrderItemDto>();
	private BigDecimal totalItemPrice;
	private BigDecimal taxPrice;
	private BigDecimal TotalAmount;
	private String status;
	
}
