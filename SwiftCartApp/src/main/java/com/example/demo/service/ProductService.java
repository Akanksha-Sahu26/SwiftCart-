package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.request.ProductRequestDTO;
import com.example.demo.dto.request.UpdateProductRequestDTO;
import com.example.demo.dto.response.PageResponseDTO;
import com.example.demo.dto.response.ProductResponseDTO;

public interface ProductService {
    ProductResponseDTO createProduct(ProductRequestDTO req);
    ProductResponseDTO getProductById(Long id);
    ProductResponseDTO getProductBySku(String sku);
    List<ProductResponseDTO> getAllProducts();
    PageResponseDTO<ProductResponseDTO> getAllProductsPaginated(int page,int size,String sortBy,String sortDir);
    List<ProductResponseDTO> getAvailableProducts();
    List<ProductResponseDTO> getProductsByCategory(String category);
    List<ProductResponseDTO> getProductsByPriceRange(double minPrice,double maxPrice);
    PageResponseDTO<ProductResponseDTO> searchProducts(String keyword,int page,int size);
    ProductResponseDTO updateProduct(Long id,UpdateProductRequestDTO req);
    void updateStock(Long id,Integer qty);
    List<ProductResponseDTO> getLowStockProducts(Integer threshold);
    boolean existsBySku(String sku);
}
