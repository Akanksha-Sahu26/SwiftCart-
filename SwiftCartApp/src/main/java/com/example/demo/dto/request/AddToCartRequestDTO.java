package com.example.demo.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
public class AddToCartRequestDTO {
	@NotNull(message = "Product id is required")
   private Long productId;
	@NotNull(message = "Quantity is required")
	@Min(value = 1,message = "Minimum quantity must be 1")
   private Integer quantity;
   
}
