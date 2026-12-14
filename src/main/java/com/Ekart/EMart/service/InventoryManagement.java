package com.Ekart.EMart.service;

import org.springframework.stereotype.Service;

import com.Ekart.EMart.entity.OrderItem;
import com.Ekart.EMart.entity.Product;
import com.Ekart.EMart.entity.ProductRating;

import jakarta.transaction.Transactional;

@Service
public class InventoryManagement {
	
	
	@Transactional
	public void stockUpdation(Product product, OrderItem order,boolean purchased) {
		if(purchased) {
			product.setStock(product.getStock() - order.getQuantity());
		}
		else {
			product.setStock(product.getStock() + order.getQuantity());
		}
	}
	
	@Transactional
	public void reviewHandler(Product product) {
		product.setNumOfReview(product.getReview().size());
		double avgrating = product.getReview().stream()
		.mapToDouble(ProductRating::getRating)
		.average()
		.orElse(0.0);
		
		product.setRating(avgrating);
		
		
	}
	
	
	
	
}
