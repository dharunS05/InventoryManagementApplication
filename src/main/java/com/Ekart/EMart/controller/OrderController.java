package com.Ekart.EMart.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.Ekart.EMart.dto.CreateOrderRequest;
import com.Ekart.EMart.dto.OrderResponseDto;
import com.Ekart.EMart.dto.OrdersDto;
import com.Ekart.EMart.dto.UpdateOrderStatusRequest;

import com.Ekart.EMart.service.OrderService;

@RestController
@RequestMapping("apis/orders")
public class OrderController {
	@Autowired
	private OrderService orderService;
	
	/*
	 * ========================================
	 * 		Order Necessary Methods
	 * ========================================
	 * */
	
	@PostMapping("create")
	public OrderResponseDto addOrder(@RequestBody CreateOrderRequest order) {
		return orderService.createOrder(order);
	}

	@GetMapping
	public ResponseEntity<java.util.List<OrdersDto>> getAllOrders() {
		return ResponseEntity.ok(orderService.findAllOrders());
	}
	
	@GetMapping("/{refid}")
	public OrdersDto getOrder(@PathVariable String refid) {
		return orderService.findByReferenceID(refid);
		
	}

	@PatchMapping("/{refid}/status")
	public ResponseEntity<OrdersDto> updateOrderStatus(@PathVariable String refid,
			@Valid @RequestBody UpdateOrderStatusRequest request) {
		return ResponseEntity.ok(orderService.updateStatus(refid, request.getStatus()));
	}

	@DeleteMapping("/{refid}")
	public ResponseEntity<Void> deleteOrder(@PathVariable String refid) {
		orderService.deleteOrder(refid);
		return ResponseEntity.noContent().build();
	}
}
