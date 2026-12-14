package com.Ekart.EMart.controller;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Ekart.EMart.dto.ProductReviewDto;
import com.Ekart.EMart.dto.ProductReviewResponseDto;
import com.Ekart.EMart.dto.ProductReviewUpdateDto;
import com.Ekart.EMart.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/apis/review")
public class ProductReviewController {
	@Autowired
	private ProductService productService;
	
	@PostMapping
	ResponseEntity<?> addreview(@RequestBody ProductReviewDto prd){
		 productService.addreview(prd);
		return ResponseEntity.status(HttpStatus.CREATED).body("Product Review is Added");
	}
	
	// PUT /api/reviews/{reviewId} — update comment and rating
    @PutMapping("/{reviewId}")
    public ResponseEntity<ProductReviewResponseDto> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ProductReviewUpdateDto updateDto) {
        ProductReviewResponseDto response = productService.updateReview(reviewId, updateDto);
        return ResponseEntity.ok(response);
    }
    // DELETE /api/reviews/{reviewId} — delete a review
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
        productService.deleteReview(reviewId);
        return ResponseEntity.noContent().build();
    }
}
