package com.Ekart.EMart.exception;

@SuppressWarnings("serial")
public class ProductNotFoundException extends ProductException {
	
	private final Long productId;

	public ProductNotFoundException(Long productId) {
		super("PRODUCT_NOT_FOUND","product not found with id:"+productId);
		this.productId = productId;
	}

	public Long getProductId() {
		return productId;
	}
	
	
	
	
}
