package com.Ekart.EMart.service;

import java.util.List;

import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.Ekart.EMart.dto.ProductImageRequestDto;
import com.Ekart.EMart.dto.ProductImageResponseDto;
import com.Ekart.EMart.dto.ProductImageUpdateDto;
import com.Ekart.EMart.entity.Product;
import com.Ekart.EMart.entity.ProductImage;
import com.Ekart.EMart.exception.ProductImageNotFoundException;
import com.Ekart.EMart.exception.ProductNotFoundException;
import com.Ekart.EMart.repository.ProductRepository;

import jakarta.transaction.Transactional;
@Service
public class ProductImageService {
	 private final ProductRepository productRepository;

	    public ProductImageService(ProductRepository productRepository) {
	        this.productRepository = productRepository;
	    }

	    // -----------------------------------------------------------------------
	    // ADD image to a product
	    // -----------------------------------------------------------------------
	    @Transactional
	    public ProductImageResponseDto addImage(Long productId, ProductImageRequestDto dto) {
	        Product product = productRepository.findById(productId)
	                .orElseThrow(() -> new ProductNotFoundException(productId));

	        // Reuse the existing entity constructor that prefixes /uploads and sets publicId
	        ProductImage image = new ProductImage(dto.getUrl(), product);

	        product.getImages().add(image);
	        productRepository.save(product);

	        return mapToResponse(image);
	    }

	    // -----------------------------------------------------------------------
	    // UPDATE image url for a product
	    // -----------------------------------------------------------------------
	    @Transactional
	    public ProductImageResponseDto updateImage(Long productId, Long imageId, ProductImageUpdateDto dto) {
	        Product product = productRepository.findById(productId)
	                .orElseThrow(() -> new ProductNotFoundException(productId));

	        ProductImage image = product.getImages().stream()
	                .filter(img -> img.getId() == imageId)
	                .findFirst()
	                .orElseThrow(() -> new ProductImageNotFoundException(imageId, productId));

	        // Same normalization as ProductImage(url, product): publicId = url, url = /uploads + url
	        image.setPublicId(dto.getUrl());
	        image.setUrl("/uploads" + dto.getUrl());

	        productRepository.save(product);

	        return mapToResponse(image);
	    }

	    // -----------------------------------------------------------------------
	    // DELETE image from a product
	    // -----------------------------------------------------------------------
	    @Transactional
	    public void deleteImage(Long productId, Long imageId) {
	        Product product = productRepository.findById(productId)
	                .orElseThrow(() -> new ProductNotFoundException(productId));

	        ProductImage image = product.getImages().stream()
	                .filter(img -> img.getId() == imageId)
	                .findFirst()
	                .orElseThrow(() -> new ProductImageNotFoundException(imageId, productId));

	        // orphanRemoval = true on Product.images handles the DB delete
	        product.getImages().remove(image);
	        productRepository.save(product);
	    }

	    // -----------------------------------------------------------------------
	    // FETCH all images for a product
	    // -----------------------------------------------------------------------
	    @Transactional
	    public List<ProductImageResponseDto> getImages(Long productId) {
	        Product product = productRepository.findById(productId)
	                .orElseThrow(() -> new ProductNotFoundException(productId));

	        return product.getImages().stream()
	                .map(this::mapToResponse)
	                .collect(Collectors.toList());
	    }

	    // -----------------------------------------------------------------------
	    // Helper — entity to response DTO
	    // -----------------------------------------------------------------------
	    private ProductImageResponseDto mapToResponse(ProductImage entity) {
	        ProductImageResponseDto dto = new ProductImageResponseDto();
	        dto.setImageId(entity.getId());
	        dto.setPublicId(entity.getPublicId());
	        dto.setUrl(entity.getUrl());
	        // Product back-reference exists on ProductImage
	        try {
	            Product parent = entity.getProduct();
	            if (parent != null) {
	                dto.setProductId(parent.getId());
	            }
	        } catch (Exception ignored) {
	            // ProductImage currently exposes no getProduct(); fall through silently
	        }
	        return dto;
	    }
}
