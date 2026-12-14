package com.Ekart.EMart.entity;


import java.util.List;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Entity
@Data
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private  Long id;
	
	@Column(nullable = false)
	@NotBlank(message = "Name Field is Mandatory")
	private String name;
	
	@Column(nullable = false)
	@NotNull(message="Price field is Mandatory")
	@PositiveOrZero
	private Double price;
	
	private String description;
	
	@Column(nullable = false)
	@NotBlank(message = "Category field mandatory ")
	private String category;
	
	
	@Column(nullable = false)
	@NotBlank(message="Seller field is Mandatory")
	private String seller;
	
	@Column(nullable = true)
	private Double rating=0.0;
	


	@Column(nullable = true)
	private Integer numOfReview = 0;
	
	
	
	@Column(nullable = false)
	@NotNull(message="Stock field is Mandatory")
	private Integer stock;
	
	//Relationship mapping with rating and images of product
	@OneToMany(cascade = jakarta.persistence.CascadeType.ALL,orphanRemoval = true)
	@JoinColumn(name = "product_id")
	List<ProductImage> images;
	
	

	@OneToMany(cascade = jakarta.persistence.CascadeType.ALL,orphanRemoval = true)
	@JoinColumn(name = "product_id")
	List<ProductRating> review;
	

	
	
	
	
	
}
