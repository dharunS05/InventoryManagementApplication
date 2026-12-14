package com.Ekart.EMart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.Ekart.EMart.entity.Product;


public interface ProductRepository extends JpaRepository<Product,Long>,JpaSpecificationExecutor<Product>{

}
