package com.Ekart.EMart.controller;

import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.Ekart.EMart.dto.ProductImageRequestDto;
import com.Ekart.EMart.dto.ProductImageResponseDto;
import com.Ekart.EMart.dto.ProductImageUpdateDto;
import com.Ekart.EMart.service.ProductImageService;


import jakarta.validation.Valid;

@RestController
public class ProductImageController {
	 @Autowired
	    private ProductImageService productImageService;

	    // POST /api/images/product/{productId} — add image
	    @PostMapping("/product/{productId}")
	    public ResponseEntity<ProductImageResponseDto> addImage(
	            @PathVariable Long productId,
	            @Valid @RequestBody ProductImageRequestDto dto) {
	        ProductImageResponseDto response = productImageService.addImage(productId, dto);
	        return new ResponseEntity<>(response, HttpStatus.CREATED);
	    }

	    // PUT /api/images/product/{productId}/image/{imageId} — update image url
	    @PutMapping("/product/{productId}/image/{imageId}")
	    public ResponseEntity<ProductImageResponseDto> updateImage(
	            @PathVariable Long productId,
	            @PathVariable Long imageId,
	            @Valid @RequestBody ProductImageUpdateDto dto) {
	        ProductImageResponseDto response = productImageService.updateImage(productId, imageId, dto);
	        return ResponseEntity.ok(response);
	    }

	    // DELETE /api/images/product/{productId}/image/{imageId} — delete image
	    @DeleteMapping("/product/{productId}/image/{imageId}")
	    public ResponseEntity<Void> deleteImage(
	            @PathVariable Long productId,
	            @PathVariable Long imageId) {
	        productImageService.deleteImage(productId, imageId);
	        return ResponseEntity.noContent().build();
	    }

	    // GET /api/images/product/{productId} — fetch all images for a product
	    @GetMapping("/product/{productId}")
	    public ResponseEntity<List<ProductImageResponseDto>> getImages(
	            @PathVariable Long productId) {
	        return ResponseEntity.ok(productImageService.getImages(productId));
	    }
}
