package com.Ekart.EMart.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Entity
public class ProductRating {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	// not mandatory if user wishes they give comment or leave empty
	private String comment;
	
	@Min(value=1)
	@Max(value=5)
	private Double rating;

	

	public ProductRating(Long id, String comment, @Min(1) @Max(5) Double rating) {
		super();
		this.id = id;
		this.comment = comment;
		this.rating = rating;
	}

	public ProductRating() {
		// TODO Auto-generated constructor stub
	}

	
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public Double getRating() {
		return rating;
	}

	public void setRating(Double rating) {
		this.rating = rating;
	}



	//Product and Product Review Relationship Mapping
	@ManyToOne
	@JoinColumn(name="product_id")
	@JsonIgnore
	private Product product;

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}
	
	
	 
}
