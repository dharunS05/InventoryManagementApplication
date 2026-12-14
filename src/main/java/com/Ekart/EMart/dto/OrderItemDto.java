package com.Ekart.EMart.dto;

import lombok.Data;

@Data
public class OrderItemDto {
	private Long id;
	private String name;
	private Integer quantity;
	private Double price;
	private String image;
}
