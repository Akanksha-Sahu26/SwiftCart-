package com.example.demo.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequestDTO {
	@NotBlank(message = "Product name is required")
	@Size(min = 2,max = 200,message = "Product name must be 2 to 200 characters")
   private String name;
	
	@Size(max = 1000,message = "Spces must be less than 1000 characters")
   private String spces;
	@NotNull(message = "Product size is required")
	@Min(value = 0, message = "Price must be greater than or equal to 0")
   private Double price;
	@NotNull(message = "Quantity is required")
	@Min(value = 0, message = "Qty must be greater than or equal to 0")
   private Integer stockQuantity;
	@Size(max = 100,message = "Category must not exceed 100 characters")
   private String category;
	@Size(max = 100,message = "Brand name must not exceed 100 characters")
   private String brand;
	@Size(max = 500,message = "Image url must not exceed 100 characters")
   private String imgUrl;
	@Size(max = 50,message = "SKU must not exceed 50 characters")
   private String sku;
   private Boolean isAvailable;
   
}
