package com.Ekart.EMart.dto;




import jakarta.validation.constraints.*;
import lombok.Data;
import jakarta.validation.Valid;
import java.util.List;

@Data
public class UpdateProductRequest{

	    @Positive(message = "Product ID must be a positive number")
	    private Long productID;

	    // No @NotBlank — optional for partial update
	    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
	    private String name;

	    // No @NotNull — optional for partial update
	    @Positive(message = "Price must be greater than zero")
	    @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
	    @DecimalMax(value = "999999.99", message = "Price cannot exceed 999999.99")
	    private Double price;

	    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
	    private String description;

	    @Size(min = 2, max = 50, message = "Category must be between 2 and 50 characters")
	    private String category;

	    @Size(min = 2, max = 100, message = "Seller name must be between 2 and 100 characters")
	    private String seller;

	    @Min(value = 0, message = "Stock cannot be negative")
	    @Max(value = 100000, message = "Stock cannot exceed 100000")
	    private Integer stock;

	    @Size(max = 10, message = "Cannot have more than 10 images")
	    @Valid
	    private List<ProductImageDto> images;
	}

