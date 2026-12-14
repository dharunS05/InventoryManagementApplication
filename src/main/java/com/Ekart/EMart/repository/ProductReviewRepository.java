package com.Ekart.EMart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Ekart.EMart.entity.ProductRating;

public interface ProductReviewRepository extends JpaRepository<ProductRating, Long> {

}
