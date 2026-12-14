package com.Ekart.EMart.dto;

import java.util.List;

import lombok.Data;

@Data
public class CreateOrderRequest {
	private List<OrderListDto> orderlist;
}
