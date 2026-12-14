package com.Ekart.EMart.exception;

@SuppressWarnings("serial")
public class ProductImageNotFoundException extends RuntimeException {
	  private final Long imageId;
	    private final Long productId;

	    public ProductImageNotFoundException(Long imageId, Long productId) {
	        super("Image not found with id: " + imageId + " for product id: " + productId);
	        this.imageId = imageId;
	        this.productId = productId;
	    }

	    public Long getImageId() {
	        return imageId;
	    }

	    public Long getProductId() {
	        return productId;
	    }

	    public String getErrorCode() {
	        return "IMAGE_NOT_FOUND";
	    }
	}

