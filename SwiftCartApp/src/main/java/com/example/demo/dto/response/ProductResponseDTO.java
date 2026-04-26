package com.example.demo.dto.response;

import java.util.List;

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
public class ProductResponseDTO {
   private Long id;
   private String name;
   private String description;
   private Double price;
   private Integer stockQuantity;
   private String category;
   private String brand;
   private String imgUrl;
   private String sku;
   private boolean isAvailable;
   private boolean inStock;
}
