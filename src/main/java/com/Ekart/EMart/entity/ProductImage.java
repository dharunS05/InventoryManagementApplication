package com.Ekart.EMart.entity;



import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class ProductImage {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private String publicId;
	private String url;
	public ProductImage(long id, String publicId, String url) {
		super();
		this.id = id;
		this.publicId = publicId;
		this.url = url;
	}
	
	@ManyToOne
	@JoinColumn(name = "product_id")
	private Product product;
	
	
	
	public Product getProduct() {
		return product;
	}



	public void setProduct(Product product) {
		this.product = product;
	}



	public ProductImage(String url, Product product) {
		this.url = "/uploads"+url;
		this.publicId = url;
		this.product = product;
	}
	
	

	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public String getPublicId() {
		return publicId;
	}
	public void setPublicId(String publicId) {
		this.publicId = publicId;
	}
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}



	public ProductImage() {
		super();
	}
	
	// add product
	
	
}
