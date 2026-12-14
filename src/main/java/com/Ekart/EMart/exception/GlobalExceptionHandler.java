package com.Ekart.EMart.exception;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	// 404 -> Product Not found Exception
	@ExceptionHandler(ProductNotFoundException.class)
	public ProblemDetail handleProductNotFound(ProductNotFoundException ex) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(
				HttpStatus.NOT_FOUND, ex.getMessage());
				
		pd.setTitle("Product Not Found");
		  pd.setType(URI.create("https://api.example.com/errors/product-not-found"));
		  pd.setProperty("errorCode", ex.getErrorCode());
		  pd.setProperty("productID", ex.getProductId());
		  
		  return pd;
	}
	
	// 409 -> conflict Insuffcient or empty stocks
	@ExceptionHandler(InsufficientStockException.class)
	public ProblemDetail handleInssuficientStock(InsufficientStockException ex) {
		boolean empty = ex.getAvaliableStock() == 0;
		
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(
				HttpStatus.CONFLICT,empty ? "Product" + ex.getProductId() +" is Out of Stock" :
					ex.getMessage());
		
		pd.setTitle(empty ? "Out of Stock " : "Insufficient Stock");
		pd.setType(URI.create(empty
                ? "https://api.example.com/errors/out-of-stock"
                : "https://api.example.com/errors/insufficient-stock"
    ));
		
		pd.setProperty("errorCode", ex.getErrorCode());
		pd.setProperty("productID", ex.getProductId());
		pd.setProperty("requestQuantity", ex.getRequestedQuantity());
		pd.setProperty("Avaliable Stock", ex.getAvaliableStock());
		return pd;
	}
		
		//404 -> Reference ID Handler
		@ExceptionHandler(ReferenceIdNotFoundException.class)
		public ProblemDetail handlerReferenceId(ReferenceIdNotFoundException ex) {
			ProblemDetail pd = ProblemDetail.forStatusAndDetail(
					HttpStatus.NOT_FOUND,
					ex.getMessage());
			
			pd.setTitle("Reference Id not found");
			pd.setType(URI.create("https://api.example.com/errors/Reference-id-not-found"));
			pd.setProperty("ErrorCode", ex.getErrorCode());
			pd.setProperty("Reference Id",ex.getReferenceId());
			
			return pd;
			
		}
		
		 // Specific: empty order -> 400
	    @ExceptionHandler(EmptyOrderException.class)
	    public ProblemDetail handleEmptyOrder(EmptyOrderException ex) {
	        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
	                HttpStatus.BAD_REQUEST, ex.getMessage());
	        pd.setTitle("Empty Order");
	        pd.setType(URI.create("https://api.example.com/errors/empty-order"));
	        pd.setProperty("errorCode", ex.getErrorCode()); // "EMPTY_ORDER"
	        return pd;
	    }
	    @ExceptionHandler(ReviewNotFoundException.class)
	    public ProblemDetail handlerReviewNotFound(ReviewNotFoundException ex) {
	    	ProblemDetail pd = ProblemDetail.forStatusAndDetail(
	    			HttpStatus.NOT_FOUND,ex.getMessage());
	    	
	    	pd.setTitle("Review ID not found");
	    	pd.setProperty("errorcode", ex.getErrorCode());
	    	pd.setProperty("reviewId",ex.getReviewId());
	    	return pd;
	    }
	    
	    @ExceptionHandler(ProductImageNotFoundException.class)
	    public ProblemDetail handlerProductImageNotFound(ProductImageNotFoundException ex) {
	    
		    	ProblemDetail pd = ProblemDetail.forStatusAndDetail(
		    			HttpStatus.NOT_FOUND,ex.getMessage());
		    	
		    	pd.setTitle("Product Image ID not found");
		    	pd.setProperty("errorcode", ex.getErrorCode());
		    	pd.setProperty("ImageId",ex.getImageId());
		    	pd.setProperty("product id", ex.getProductId());
		    	return pd;
	    }
	    
	    @ExceptionHandler(MethodArgumentNotValidException.class)
	    public ProblemDetail handleMethodArgummentNotvalid(MethodArgumentNotValidException ex) {
	    	ProblemDetail pd = ProblemDetail.forStatusAndDetail(
	    			HttpStatus.NOT_FOUND,ex.getMessage());
	    	
	    	pd.setTitle("Validation Error");
	    	pd.setProperty("Error", ex.getFieldError().getDefaultMessage());
	    	return pd;
	    }
	
	
}
