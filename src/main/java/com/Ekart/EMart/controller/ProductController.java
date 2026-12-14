package com.Ekart.EMart.controller;



import java.util.List;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.Ekart.EMart.dto.BulkProductAddRequest;
import com.Ekart.EMart.dto.ProductDto;
import com.Ekart.EMart.dto.ProductRemoveReq;
import com.Ekart.EMart.dto.ProductUpdateRequest;
import com.Ekart.EMart.dto.UpdateProductRequest;
import com.Ekart.EMart.entity.Product;
import com.Ekart.EMart.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {
	@Autowired
	private ProductService productService;
	
	/*
	 * 	=====================================
	 * 		Product ADD/ UPDATE Operations
	 *  =====================================
	 */
	//=======================================================================
	@PostMapping("add")
	public ProductDto addProduct(@RequestBody @Valid ProductUpdateRequest req) {
		return productService.addProduct(req);
	}
	
	//=======================================================================
	@PostMapping("addbulk")
	public ResponseEntity<String> addMultipleProduct(@RequestBody BulkProductAddRequest req) {
		String multipleProducts = productService.addMultipleProducts(req);
		return ResponseEntity.ok(multipleProducts);
	}
	
	//=======================================================================
	
	@PatchMapping("update")
	public ResponseEntity<ProductDto> updateProduct(
	        @Valid @RequestBody UpdateProductRequest request) {

	    ProductDto updated = productService.updateProduct(request);
	    return ResponseEntity.ok(updated);
	}
	//=======================================================================
	//          Fetching Operations
	//=======================================================================
	@GetMapping
	public ResponseEntity<Map<String, Object>> getAllProducts(@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "5") int size) {
		Map<String, Object> products =  productService.getProducts(page,size);
		return ResponseEntity.ok(products);
	}
	
	//=======================================================================
	
	@GetMapping("/{id}")
	public ResponseEntity<Product> findProductById(@PathVariable("id") Long id) {
		Product product = productService.findProductById(id);
		return ResponseEntity.ok(product);
	}
	
	//=======================================================================
	
	@GetMapping("/search")
	public List<Product> searchProducts(@RequestParam(required = false) String category, 
			@RequestParam(required = false) Double minPrice,
			@RequestParam(required = false) Double maxPrice,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false,defaultValue = "1.0") Double rating){
		List<Product> searchProduct = productService.searchProduct(category, 
				minPrice,
				maxPrice,
				keyword,
				rating);
		return searchProduct;
	}
	//=======================================================================

	//=======================================================================
	//         <-    Delete Operations   -> 
	//=======================================================================
	@DeleteMapping("delete")
	public ResponseEntity<String> deleteById(ProductRemoveReq req) {
		String removeProduct = productService.removeProduct(req);
		return ResponseEntity.ok(removeProduct);
	}
	
	//=======================================================================\
	@DeleteMapping("deleteall")
	public ResponseEntity<String> deleteAll() {
		String removeAllProduct = productService.removeAllProduct();
		return ResponseEntity.ok(removeAllProduct);
		}
	
}
