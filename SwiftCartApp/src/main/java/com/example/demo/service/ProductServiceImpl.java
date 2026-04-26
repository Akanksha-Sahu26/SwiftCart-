package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.example.demo.dto.request.ProductRequestDTO;
import com.example.demo.dto.request.UpdateProductRequestDTO;
import com.example.demo.dto.response.PageResponseDTO;
import com.example.demo.dto.response.ProductResponseDTO;
import com.example.demo.entity.Product;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ProductServiceImpl implements ProductService{
    private ProductRepository repo;
    private AIService aiService;
    @Autowired
	public ProductServiceImpl(ProductRepository repo,AIService aiService) {
		super();
		this.repo = repo;
		this.aiService=aiService;
	}

	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public ProductResponseDTO createProduct(ProductRequestDTO req) {
		if(req.getSku()!=null && repo.existsBySku(req.getSku()))
		{
			throw new DuplicateResourceException("Product", "sku", req.getSku());
		}
		Product product=Product.builder()
				.name(req.getName())
				.description(aiService.generateProductDescription(req.getName(), req.getCategory(), req.getSpces()))
				.price(req.getPrice())
				.brand(req.getBrand())
				.stockQuantity(req.getStockQuantity())
				.category(req.getCategory())
				.imageUrl(req.getImgUrl())
				.sku(req.getSku())
				.isAvailable(req.getIsAvailable()!=null?req.getIsAvailable():true)
				.build();
		return mapToProductResponseDTO(repo.save(product)); 		
	}

	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public ProductResponseDTO getProductById(Long id) {
		Product product=findProductById(id);
		return mapToProductResponseDTO(product);
	}

	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public ProductResponseDTO getProductBySku(String sku) {
		Optional<Product> optional=repo.findBySku(sku);
		if(optional.isPresent())
		{
			return mapToProductResponseDTO(optional.get());
		}
		throw new ResourceNotFoundException("Product","sku", sku);
	}

	@Override
	public List<ProductResponseDTO> getAllProducts() {
		List<Product> products=repo.findAll();
		List<ProductResponseDTO> resp=new ArrayList<>();
		for(Product product:products)
		{
			resp.add(mapToProductResponseDTO(product));
		}
		return resp;
	}

	@Override
	public PageResponseDTO<ProductResponseDTO> getAllProductsPaginated(int page, int size, String sortBy,
			String sortDir) {
		Pageable pageable=createPageable(page, size, sortBy, sortDir);
		Page< Product> productpage=repo.findAll(pageable);
		return mapToPageResponseDTO(productpage);
	}

	@Override
	public List<ProductResponseDTO> getAvailableProducts() {
		List<Product> products=repo.findByIsAvailableTrue();
		List<ProductResponseDTO> resp=new ArrayList<>();
		for(Product product:products)
		{
			resp.add(mapToProductResponseDTO(product));
		}
		return resp;
	}

	@Override
	public List<ProductResponseDTO> getProductsByCategory(String category) {
		List<Product> products=repo.findByCategoryIgnoreCase(category.trim());
		List<ProductResponseDTO> resp=new ArrayList<>();
		for(Product product:products)
		{
			resp.add(mapToProductResponseDTO(product));
		}
		return resp;
	}

	@Override
	public List<ProductResponseDTO> getProductsByPriceRange(double minPrice, double maxPrice) {
		List<Product> products=repo.findByPriceBetween(minPrice, maxPrice);
		List<ProductResponseDTO> resp=new ArrayList<>();
		for(Product product:products)
		{
			resp.add(mapToProductResponseDTO(product));
		}
		return resp;
	}

	@Override
	public PageResponseDTO<ProductResponseDTO> searchProducts(String keyword, int page, int size) {
		Pageable pageable=PageRequest.of(page, size);
		Page<Product> products=repo.searchProducts(keyword, pageable);
		return mapToPageResponseDTO(products);
	}

	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public ProductResponseDTO updateProduct(Long id, UpdateProductRequestDTO req) {
		Product product=findProductById(id);
		if(req.getName()==null && req.getDescription()==null && req.getPrice()==null && req.getStockQuantity()==null && req.getCategory()==null && req.getBrand()==null && req.getImgUrl()==null && req.getSku()==null && req.getIsAvailable()==null )
		{
			throw new  IllegalArgumentException("Atleast one field must be present for updation");
		}
		if(req.getName()!=null)
		{
			if(req.getName().isBlank())
			{
				throw new IllegalArgumentException("Product name cannot be left blank");
			}
			product.setName(req.getName().trim());
		}
		if(req.getDescription()!=null)
		{
			if(req.getDescription().isBlank())
			{
				throw new IllegalArgumentException("Product description cannot be left blank");
			}
			product.setDescription(req.getDescription().trim());
		}
		if(req.getPrice()!=null)
		{
			product.setPrice(req.getPrice());
		}
		if(req.getStockQuantity()!=null)
		{
			product.setStockQuantity(req.getStockQuantity());
		}
		if(req.getCategory()!=null)
		{
			if(req.getCategory().isBlank())
			{
				throw new IllegalArgumentException("Product category cannot be left blank");
			}
			product.setCategory(req.getCategory().trim());
		}
		if(req.getSku()!=null)
		{
			if(req.getSku().isBlank())
			{
				throw new IllegalArgumentException("Product SKU cannot be left blank");
			}
			String newSku=req.getSku().trim();
			if(!newSku.equals(product.getSku()) && repo.existsBySku(newSku))
			{
				throw new DuplicateResourceException("Product", "SKU",newSku);
			}
			product.setSku(newSku);
		}
		if(req.getIsAvailable()!=null)
		{
			product.setIsAvailable(req.getIsAvailable());
		}
		Product updatedProduct=repo.save(product);
		return mapToProductResponseDTO(updatedProduct);
	}

	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public void updateStock(Long id, Integer qty) {
		Product product=findProductById(id);
		int newQty=product.getStockQuantity()+qty;
		if(newQty<0)
		{
			throw new IllegalArgumentException("Quantity must be a positive value");	
		}
		product.setStockQuantity(newQty);
		repo.save(product);
	}

	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public List<ProductResponseDTO> getLowStockProducts(Integer threshold) {
		if(threshold<0)
		{
			throw new IllegalArgumentException("Threshold must be a positive value");
		}
		
		List<Product> products=repo.findLowStockProducts(threshold);
				List<ProductResponseDTO> resp=new ArrayList<>();
				for(Product product:products)
				{
					resp.add(mapToProductResponseDTO(product));
				}
				return resp;
				
	}

	@Override
	public boolean existsBySku(String sku) {
		return repo.existsBySku(sku);
	}
	private Product findProductById(Long id)
	{
		Optional<Product> opt=repo.findById(id);
		if(opt.isPresent())
		{
			return opt.get();
		}
		throw new ResourceNotFoundException("Product", "id", id);
	}
	private Pageable createPageable(int page, int size, String sortBy,String sortDir)
	{
		Sort sort;
		if(sortDir.equalsIgnoreCase("desc"))
		{
			sort=Sort.by(sortBy).descending();
		}
		else {
			sort=Sort.by(sortBy).ascending();	
		}
		return PageRequest.of(page, size, sort);
	}
	private ProductResponseDTO mapToProductResponseDTO(Product product)
	{
		return ProductResponseDTO.builder()
				.id(product.getId())
				.name(product.getName())
				.description(product.getDescription())
				.price(product.getPrice())
				.stockQuantity(product.getStockQuantity())
				.category(product.getCategory())
				.brand(product.getBrand())
				.imgUrl(product.getImageUrl())
				.sku(product.getSku())
				.isAvailable(product.getIsAvailable())
				.inStock(product.getStockQuantity()>0)
				.build();
	}
	private PageResponseDTO<ProductResponseDTO> mapToPageResponseDTO(Page<Product> page)
	{
		List<ProductResponseDTO> productPage=new ArrayList<>();
		for(Product product:page.getContent())
		{
			productPage.add(mapToProductResponseDTO(product));
		}
		 return PageResponseDTO.<ProductResponseDTO>builder()
				    .content(productPage)
	    			.pageNumber(page.getNumber())
	    			.pageSize(page.getSize())
	    			.totalElements(page.getTotalElements())
	    			.totalPages(page.getTotalPages())
	    			.first(page.isFirst())
	    			.last(page.isLast())
	    			.hasNext(page.hasNext())
	    			.hasPrevious(page.hasPrevious())
	    			.build();
	}
	

}
