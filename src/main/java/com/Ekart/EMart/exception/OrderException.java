package com.Ekart.EMart.exception;

@SuppressWarnings("serial")
public class OrderException  extends RuntimeException{
	private final String errorCode;

	protected OrderException(String errorCode,String message) {
		super(message);
		this.errorCode = errorCode;
	}

	public String getErrorCode() {
		return errorCode;
	}
	
	
	
	
}
