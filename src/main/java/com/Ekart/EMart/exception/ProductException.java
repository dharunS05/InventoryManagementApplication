package com.Ekart.EMart.exception;

@SuppressWarnings("serial")
public abstract class ProductException  extends RuntimeException {
	private final String errorCode;
	
	protected ProductException(String errorCode,String message) {
		super(message);
		this.errorCode = errorCode;
	}
	
	public String getErrorCode() {
		return errorCode;
	}
}
