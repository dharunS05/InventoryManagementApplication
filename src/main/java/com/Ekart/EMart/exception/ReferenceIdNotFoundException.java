package com.Ekart.EMart.exception;

@SuppressWarnings("serial")
public class ReferenceIdNotFoundException  extends OrderException{
	private final String referenceId;

	public ReferenceIdNotFoundException(String referenceId) {
		super("REFERENCE_ID_NOT_FOUND","reference id not found with :"+referenceId);
		this.referenceId = referenceId;
	}

	public String getReferenceId() {
		return referenceId;
	}
	
	
}
