package com.Ekart.EMart.exception;

public class InsufficientStockException extends ProductException {
	/**
	 * It Handle the Stock Insufficiency Problems
	 */
	private static final long serialVersionUID = 3279895473425807885L;
	private final Long productId;
	private final Integer requestedQuantity;
	private final Integer avaliableStock;
	public InsufficientStockException(Long productId, Integer requestedQuantity,
			Integer avaliableStock) {
		super("INSUFFICIENT_STOCK",
				String.format("Product %d: requested %d but only %d avaliable",
						productId,requestedQuantity,avaliableStock));
		this.productId = productId;
		this.requestedQuantity = requestedQuantity;
		this.avaliableStock = avaliableStock;
	}
	public Long getProductId() {
		return productId;
	}
	public Integer getRequestedQuantity() {
		return requestedQuantity;
	}
	public Integer getAvaliableStock() {
		return avaliableStock;
	}
	
	
	

}
