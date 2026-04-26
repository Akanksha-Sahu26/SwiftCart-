package com.example.demo.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.request.ProductRequestDTO;
import com.example.demo.dto.request.UpdateProductRequestDTO;
import com.example.demo.dto.response.ApiResponseDTO;
import com.example.demo.dto.response.PageResponseDTO;
import com.example.demo.dto.response.ProductResponseDTO;
import com.example.demo.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@CrossOrigin(origins="*")
public class ProductController {
	private final ProductService service;
	@PostMapping
	public ResponseEntity<ApiResponseDTO<ProductResponseDTO>> createProduct(@Valid @RequestBody ProductRequestDTO req) {
	    ProductResponseDTO product = service.createProduct(req);
	    return ResponseEntity.ok(ApiResponseDTO.success(product));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponseDTO<ProductResponseDTO>> getProductById(@PathVariable Long id) {
	    ProductResponseDTO product = service.getProductById(id);
	    return ResponseEntity.ok(ApiResponseDTO.success(product));
	}
	@GetMapping("/sku/{sku}")
	public ResponseEntity<ApiResponseDTO<ProductResponseDTO>> getProductBySku(@PathVariable String sku) {
	    ProductResponseDTO product = service.getProductBySku(sku);
	    return ResponseEntity.ok(ApiResponseDTO.success(product));
	}
	@GetMapping("/all")
	public ResponseEntity<ApiResponseDTO<List<ProductResponseDTO>>> getAllProducts() {
	    List<ProductResponseDTO> products = service.getAllProducts();
	    return ResponseEntity.ok(
	        ApiResponseDTO.success("Fetched " + products.size() + " products", products)
	    );
	}
	@GetMapping
	public ResponseEntity<ApiResponseDTO<PageResponseDTO<ProductResponseDTO>>> getAllProductsPaginated(
		@RequestParam(defaultValue = "0")	int page,@RequestParam(defaultValue = "10")int size,@RequestParam(defaultValue = "id")String sortBy,@RequestParam(defaultValue = "asc")String dir
			) 
	{
	    PageResponseDTO<ProductResponseDTO> products = service.getAllProductsPaginated(page, size, sortBy, dir);
	    return ResponseEntity.ok( ApiResponseDTO.success( products));
	}
	@GetMapping("/available")
	public ResponseEntity<ApiResponseDTO<List<ProductResponseDTO>>> getAvailableProducts() {
	    List<ProductResponseDTO> products = service.getAvailableProducts();
	    return ResponseEntity.ok(
	        ApiResponseDTO.success(products));
	}
	
	@GetMapping("/category/{category}")
	public ResponseEntity<ApiResponseDTO<List<ProductResponseDTO>>> getProductsByCategory( @PathVariable String category) {
	    List<ProductResponseDTO> products = service.getProductsByCategory(category);
	    return ResponseEntity.ok(
	        ApiResponseDTO.success(products));
	}
	
	@GetMapping("/price-range")
	public ResponseEntity<ApiResponseDTO<List<ProductResponseDTO>>> getProductsByPriceRange(@RequestParam double min,@RequestParam double max) {
	    List<ProductResponseDTO> products = service.getProductsByPriceRange(min, max);
	    return ResponseEntity.ok(
	        ApiResponseDTO.success(products));
	}
	
	@GetMapping("/search")
	public ResponseEntity<ApiResponseDTO<PageResponseDTO<ProductResponseDTO>>> searchProduct(@RequestParam String keyword,
		@RequestParam(defaultValue = "0")	int page,@RequestParam(defaultValue = "10")int size) 
	{
	    PageResponseDTO<ProductResponseDTO> products = service.searchProducts(keyword, page, size);
	    return ResponseEntity.ok( ApiResponseDTO.success( products));
	}
	@PutMapping("/{id}")
	public ResponseEntity<ApiResponseDTO<ProductResponseDTO>> updateProduct(@PathVariable Long id,@Valid @RequestBody UpdateProductRequestDTO req) {
	    ProductResponseDTO product = service.updateProduct(id, req);
	    return ResponseEntity.ok(ApiResponseDTO.success("Product updated successfully",product));
	}
	
	@PatchMapping("/{id}/stock")
	public ResponseEntity<ApiResponseDTO<Void>> updateStock(@PathVariable Long id,@RequestParam Integer quantity) {
	    service.updateStock(id, quantity);
	    return ResponseEntity.ok(ApiResponseDTO.success("Stock updated successfully"));
	}
	@GetMapping("/low-stock")
	public ResponseEntity<ApiResponseDTO<List<ProductResponseDTO>>> getLowStockProducts(@RequestParam(defaultValue = "10") Integer threshold) {
	    List<ProductResponseDTO> products = service.getLowStockProducts(threshold);
	    return ResponseEntity.ok(
	        ApiResponseDTO.success(products));
	}
	@GetMapping("check-sku/{sku}")
	public ResponseEntity<ApiResponseDTO<Boolean>> existsBySku(@PathVariable String sku)
	{
		boolean exists=service.existsBySku(sku);
		return ResponseEntity.ok(ApiResponseDTO.success(exists?"Sku already exists":"Sku is available"));
	}
	
}
