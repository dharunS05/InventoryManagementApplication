package com.Ekart.EMart.service;


import java.util.ArrayList;


import java.util.HashMap;


import java.util.List;
import java.util.Map;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.Ekart.EMart.dto.BulkProductAddRequest;
import com.Ekart.EMart.dto.ProductDto;
import com.Ekart.EMart.dto.ProductImageDto;
import com.Ekart.EMart.dto.ProductRemoveReq;
import com.Ekart.EMart.dto.ProductReviewDto;
import com.Ekart.EMart.dto.ProductReviewResponseDto;
import com.Ekart.EMart.dto.ProductReviewUpdateDto;
import com.Ekart.EMart.dto.ProductUpdateRequest;
import com.Ekart.EMart.dto.UpdateProductRequest;
import com.Ekart.EMart.entity.Product;
import com.Ekart.EMart.entity.ProductImage;
import com.Ekart.EMart.entity.ProductRating;
import com.Ekart.EMart.exception.EmptyOrderException;
import com.Ekart.EMart.exception.ProductNotFoundException;
import com.Ekart.EMart.exception.ReviewNotFoundException;
import com.Ekart.EMart.repository.ProductRepository;
import com.Ekart.EMart.repository.ProductReviewRepository;
import com.Ekart.EMart.specification.ProductSpecification;

import jakarta.transaction.Transactional;


@Service
public class ProductService {
	@Autowired
	private InventoryManagement inventory;
	private ProductRepository productRepository;
	private ProductReviewRepository productReviewRepository;
	
	public ProductService(ProductRepository productRepository,ProductReviewRepository productReviewRepository) {
		this.productRepository = productRepository;
		this.productReviewRepository = productReviewRepository;
	}
	

	
	/*
	 * 	=====================================
	 * 		Product Fetch Operations
	 *  =====================================
	 */
	
	//It Returns all Available Products 
	public Map<String, Object> getProducts(int page,int size){
		Pageable pageable = PageRequest.of(page,size);
		Page<Product> products = productRepository.findAll(pageable);
		List<ProductDto> productsDto = products.stream().map(this::convertDto).collect(Collectors.toList());
	
		Map<String, Object> product = new HashMap<String, Object>();
		product.put("noOfProducts", products.getTotalElements());
		product.put("products", productsDto);
		return product;
	}
	
	//=======================================================================
	
	//DTO -> Product 
	public ProductDto convertDto(Product product) {
		ProductDto productDto = new ProductDto();
		productDto.setId(product.getId());
		productDto.setName(product.getName());
		productDto.setCategory(product.getCategory());
		productDto.setDescription(product.getDescription());
		productDto.setPrice(product.getPrice());
		productDto.setSeller(product.getSeller());
		productDto.setNumOfReview(product.getNumOfReview());
		productDto.setRating(product.getRating());
		productDto.setStock(product.getStock());
		
		//  Convert the Product Review:
		List<ProductReviewDto> productreviews = product.getReview().stream().map( review ->{
			ProductReviewDto productReviewDto = new ProductReviewDto();
		
			productReviewDto.setProductId(product.getId());
			productReviewDto.setRating(review.getRating());
			productReviewDto.setComment(review.getComment());
			return productReviewDto;
		}).collect(Collectors.toList());
		
		productDto.setReview(productreviews);
		
		// convert the productImage entity to dto
		List<ProductImageDto> productimages = product.getImages().stream().map(images ->{
			ProductImageDto productImageDto = new ProductImageDto();
			productImageDto.setUrl(images.getPublicId());
			return productImageDto;
		}).collect(Collectors.toList());
		
		productDto.setImages(productimages);
		return productDto;
	
	}
	
	//=======================================================================
	
	// find by id
	public Product findProductById(Long id) {
		Product product = productRepository.findById(id).orElseThrow(()->new ProductNotFoundException(id));
		return product;
	}
	
	
	//=======================================================================
	
	//filter by category, minPrice, maxPrice
	public List<Product> searchProduct(String category, Double minPrice,Double maxPrice,String keyword,Double rating) {
		Specification<Product> spec =  Specification.where(ProductSpecification.hasCategory(category)) 
				.and(ProductSpecification.priceFilter(minPrice, maxPrice))
				.and(ProductSpecification.keywordFilter(keyword))
				.and(ProductSpecification.ratingFilter(rating));
		return productRepository.findAll(spec);
	}
	
	
	
	/*
	 * 	=====================================
	 * 		Product Review Handle Operations
	 *  =====================================
	 */

	//=======================================================================
	//REVIEW ADDING SECTION
	@Transactional
	public ProductRating addreview(ProductReviewDto prd) {
		Product product = productRepository.findById(prd.getProductId()).orElseThrow(()->new ProductNotFoundException(prd.getProductId()));
		ProductRating productrating = new ProductRating();
		productrating.setComment(prd.getComment());
		productrating.setRating(prd.getRating());
		productrating.setProduct(product);
		ProductRating saved = productReviewRepository.save(productrating);
		
		// update the rating and products
		inventory.reviewHandler(product);
		
		return saved;
	}
	//=======================================================================
	
	 // -----------------------------------------------------------------------
    // UPDATE review — only comment and rating are mutable
    // -----------------------------------------------------------------------
    @Transactional
    public ProductReviewResponseDto updateReview(Long reviewId, ProductReviewUpdateDto dto) {
        ProductRating existing = productReviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));

        existing.setComment(dto.getComment());
        existing.setRating(dto.getRating());

        ProductRating updated = productReviewRepository.save(existing);
        
        //review Updation 
         Product byId = productRepository.findById(updated.getProduct().getId()).orElseThrow(() -> new ProductNotFoundException(updated.getProduct().getId()));
         inventory.reviewHandler(byId);
        return mapToResponse(updated);
    }
	
    private ProductReviewResponseDto mapToResponse(ProductRating entity) {
        ProductReviewResponseDto dto = new ProductReviewResponseDto();
        dto.setReviewId(entity.getId());
        dto.setComment(entity.getComment());
        dto.setRating(entity.getRating());
        if (entity.getProduct() != null) {
            dto.setProductId(entity.getProduct().getId());
            dto.setProductName(entity.getProduct().getName());
        }
        return dto;
    }
    
 // -----------------------------------------------------------------------
    // DELETE review
    // -----------------------------------------------------------------------
    @Transactional
    public void deleteReview(Long reviewId) {
        ProductRating existing = productReviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
        productReviewRepository.delete(existing);
    }


	/*
	 * 	=====================================
	 * 		Product ADD/ UPDATE Operations
	 *  =====================================
	 */
	
	
	//=======================================================================
	@Transactional
	public ProductDto addProduct(ProductUpdateRequest req) {
		if(req == null) {
			throw new EmptyOrderException();
		}
		Product mapProduct = mapProduct(req);
		productRepository.save(mapProduct);
		
		ProductDto convertDto = convertDto(mapProduct);
		
		
		return convertDto;
		}
	
	
	//===========================================================================
	@Transactional
	public String addMultipleProducts(BulkProductAddRequest req) {
		if(req  == null || req.getProducts().isEmpty()) {
			throw new EmptyOrderException("Bulk Add Products List are Empty");
		}
		
		List<Product> product = req.getProducts().stream().map(this::mapProduct).toList();
		
		productRepository.saveAll(product);
		return "Products are saved";
	}
	
	
	//============================================================================
	@Transactional
	public ProductDto updateProduct(UpdateProductRequest req) {
		if(req == null) {
			throw new EmptyOrderException("Product Updation Fields are Empty");
		}
		
		Product updateProduct = productRepository.findById(req.getProductID()).orElseThrow(()-> new ProductNotFoundException(req.getProductID()));
		
		if(req.getName() != null && !req.getName().isBlank()) {
			updateProduct.setName(req.getName());
		}
		
		if(req.getPrice() != null) {
			updateProduct.setPrice(req.getPrice());
		}
		if(req.getCategory() != null && !req.getCategory().isBlank()) {
			updateProduct.setCategory(req.getCategory());
		}
		if(req.getDescription()!= null && !req.getDescription().isBlank()) {
			updateProduct.setDescription(req.getDescription());
		}
		if(req.getSeller() != null && !req.getSeller().isBlank()) {
			updateProduct.setSeller(req.getSeller());
		}
		if(req.getStock() != null) {
			updateProduct.setStock(req.getStock());
		}
		if(req.getImages() != null && !req.getImages().isEmpty()) {
			updateProduct.setImages(mapImages(req.getImages()));
		}
		
		 
		
		// save the updated Product
		productRepository.save(updateProduct);
		
		ProductDto convertProduct = convertDto(updateProduct);
		return convertProduct;
	
	
	 
}
	//=======================================================================
	
		/*
		 * 	=====================================
		 * 		Product Deletion Operations
		 *  =====================================
		 */
	//=======================================================================
	
	@Transactional
	public String removeProduct(ProductRemoveReq req) {
		if(productRepository.existsById(req.getProductId())) {
			productRepository.deleteById(req.getProductId());
		}
		else {
			throw new ProductNotFoundException(req.getProductId());
		}
		
		return "Product ID: "+req.getProductId()+" Removed From Database";
	}
	
	//=======================================================================
	@Transactional
	public String removeAllProduct() {
		if(productRepository.count() != 0) {
			productRepository.deleteAll();
		}
		
		return "All Product Details are Removed";
	}
	
	
	//=======================================================================
	private List<ProductImage> mapImages(List<ProductImageDto> dtos) {
        return dtos.stream()
                .map(dto -> {
                    ProductImage img = new ProductImage();
                    img.setUrl("/uploads"+dto.getUrl());
                    img.setPublicId(dto.getUrl());
                    return img;
                })
                .toList();
    }
	
	//=======================================================================
	private Product mapProduct(ProductUpdateRequest req) {
		Product product = new Product();
		product.setName(req.getName());
		product.setCategory(req.getCategory());
		product.setDescription(req.getDescription());
		product.setPrice(req.getPrice());
		product.setNumOfReview(0);
		product.setRating(0.0);
		
		product.setSeller(req.getSeller());
		product.setStock(req.getStock());
		
		if(req.getImages() == null) { 
			product.setImages(new ArrayList<ProductImage>());
		}
		else {
		
		List<ProductImage>  collect = mapImages(req.getImages());
		
		product.setImages(collect);
		}
		
		product.setReview(new ArrayList<ProductRating>());
		
		return product;
	}

}


/*
 * 
 *
 */