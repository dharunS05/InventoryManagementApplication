package com.Ekart.EMart.dto;

import java.util.List;






public class ProductDto {
	private  Long id;
	private String name;
	private double price;
	private String description;
	private String category;
	private String seller;
	private double rating=0.0;
	
	
	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	private int numOfReview = 0;
	
	private Integer stock;
	
	//Relationship mapping with rating and images of product
	List<ProductImageDto> images;
	
	List<ProductReviewDto> review;
	
	
	
	
	public List<ProductReviewDto> getReview() {
		return review;
	}

	public void setReview(List<ProductReviewDto> review) {
		this.review = review;
	}

	

	public Long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getSeller() {
		return seller;
	}

	public void setSeller(String seller) {
		this.seller = seller;
	}

	public double getRating() {
		return rating;
	}

	public List<ProductImageDto> getImages() {
		return images;
	}

	public void setImages(List<ProductImageDto> productimages) {
		this.images = productimages;
	}

	public void setRating(double rating) {
		this.rating = rating;
	}

	public int getNumOfReview() {
		return numOfReview;
	}

	public void setNumOfReview(int numOfReview) {
		this.numOfReview = numOfReview;
	}

	public Integer getStock() {
		return stock;
	}

	public void setStock(Integer stock) {
		this.stock = stock;
	}

	public ProductDto() {
		
	}

	
	

}
