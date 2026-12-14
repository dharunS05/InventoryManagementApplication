package com.Ekart.EMart.exception;

@SuppressWarnings("serial")
public class ReviewNotFoundException  extends ProductException{
	private final Long reviewId;
	public ReviewNotFoundException(Long reviewId) {
		super("REVIEWID-NOT-FOUND", "ReView Id Not Found"+reviewId);
		// TODO Auto-generated constructor stub
		this.reviewId = reviewId;
	}
	public Long getReviewId() {
		return reviewId;
	}
	
	
	
}
