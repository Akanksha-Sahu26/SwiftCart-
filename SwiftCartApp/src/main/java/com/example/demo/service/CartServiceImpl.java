package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.example.demo.dto.request.AddToCartRequestDTO;
import com.example.demo.dto.request.UpdateCartItemRequestDTO;
import com.example.demo.dto.response.CartItemResponseDTO;
import com.example.demo.dto.response.CartResponseDTO;
import com.example.demo.entity.Cart;
import com.example.demo.entity.CartItem;
import com.example.demo.entity.Product;
import com.example.demo.exception.InsufficientStockException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CartItemRepository;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.ProductRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class CartServiceImpl implements CartService{
	private CartRepository cartRepo;
	private ProductRepository prodRepo;
	private CartItemRepository cartItemRepo;
    
	@Autowired
	public CartServiceImpl(CartRepository cartRepo, ProductRepository prodRepo, CartItemRepository cartItemRepo) {
		super();
		this.cartRepo = cartRepo;
		this.prodRepo = prodRepo;
		this.cartItemRepo = cartItemRepo;
	}
    
	private Cart getCart(Long userId)
	{
		Optional<Cart> opt=cartRepo.findByUserId(userId);
		if(opt.isEmpty())
		{
			throw new ResourceNotFoundException("cart", "userId",userId);
		}
		return opt.get();
	}
	private Product findProductById(Long id)
	{
		Optional<Product> opt=prodRepo.findById(id);
		if(opt.isEmpty())
		{
			throw new ResourceNotFoundException("Product", "product Id",id);
		}
		return opt.get();
	}
	private CartItem findCartItemById(Long cartItemId)
	{
		Optional<CartItem> opt=cartItemRepo.findById(cartItemId);
		if(opt.isEmpty())
		{
			throw new ResourceNotFoundException("CartItem", "cartItem Id",cartItemId);
		}
		return opt.get();
	}
	private void validateProductAvailability(Product product,int qty)
	{
		if(!product.getIsAvailable())
		{
			throw new InsufficientStockException(product.getName()+" is not avialable");
		}
		if(product.getStockQuantity()<qty)
		{
			throw new InsufficientStockException("Insufficient Stock for "+product.getName()+". Available: "+product.getStockQuantity()+", Requested:"+qty);
		}
	}
	private CartResponseDTO mapToCartResponseDTO(Cart cart)
	{
		List<CartItemResponseDTO> items=new ArrayList<>();
		for(CartItem item:cart.getCartItems())
		{
			items.add(mapToCartItemResponseDTO(item));
		}
		return CartResponseDTO.builder()
				.id(cart.getId())
				.userId(cart.getUser().getId())
				.username(cart.getUser().getFullName())
				.items(items)
				.totalItems(cart.getTotalItem())
				.totalAmount(cart.getTotalAmount())
				.createdAt(cart.getCreatedAt())
				.updatedAt(cart.getUpdatedAt())
				.build();
	}
	private CartItemResponseDTO mapToCartItemResponseDTO(CartItem cartItem)
	{
		Product product=cartItem.getProduct();
		return CartItemResponseDTO.builder()
				.id(cartItem.getId())
				.productId(product.getId())
				.productName(product.getName())
				.productImage(product.getImageUrl())
				.productSku(product.getSku())
				.unitPrice(product.getPrice())
				.quantity(cartItem.getQuantity())
				.subTotal(cartItem.getSubTotal())
				.availableStock(product.getStockQuantity())
				.addedAt(cartItem.getAddedAt())
				.build();
				
	}
	@Override
	public CartResponseDTO getCartByUserId(Long userId) {
		Cart cart=getCart(userId);
		return mapToCartResponseDTO(cart);
	}

	@Override
	@PreAuthorize("hasRole('USER')")
	public CartResponseDTO addItemToCart(Long userId, AddToCartRequestDTO dto) {
		Cart cart=getCart(userId);
		Product product=findProductById(dto.getProductId());
		
		Optional<CartItem> optional= cartItemRepo.findByCartIdAndProductId(cart.getId(), dto.getProductId());
		if(optional.isPresent())
		{
			CartItem cartItem=optional.get();
			int newQty=cartItem.getQuantity()+dto.getQuantity();
			validateProductAvailability(product,newQty);
			cartItem.setQuantity(newQty);
			cartItem.calculateSubTotal();
		}
		else {
			validateProductAvailability(product, dto.getQuantity());
			CartItem cartItem=CartItem.builder()
					.product(product)
					.quantity(dto.getQuantity())
					.unitPrice(product.getPrice())
					.build();
			cartItem.calculateSubTotal();
			cart.addCartItem(cartItem);
		}
		cartRepo.save(cart);
		return mapToCartResponseDTO(cart);
	}

	@Override
	@PreAuthorize("hasRole('USER')")
	// overwrites the existing qty with dto's qty
	public CartResponseDTO updateCartItem(Long userId, Long cartItemId, UpdateCartItemRequestDTO dto) {
		Cart cart=getCart(userId);
		CartItem item=findCartItemById(cartItemId);
		if(!item.getCart().getId().equals(cart.getId()))
		{
			throw new ResourceNotFoundException("CartItem","id", item);
		}
		validateProductAvailability(item.getProduct(),dto.getQuantity());
		item.setQuantity(dto.getQuantity());
		item.calculateSubTotal();
		cart.recalculateTotals();
		cartRepo.save(cart);
		return mapToCartResponseDTO(cart);
		
	}

	@Override
	@PreAuthorize("hasRole('USER')")
	public CartResponseDTO removeItemFromCart(Long userId, Long cartItemId) {
		Cart cart=getCart(userId);
		CartItem item=findCartItemById(cartItemId);
		cart.removeItem(item);
		cart.recalculateTotals();
		Cart cart2= cartRepo.save(cart);
		return mapToCartResponseDTO(cart2);
	}

	@Override
	public CartResponseDTO clearCart(Long userId) {
		Cart cart=getCart(userId);
		cart.clearCart();
		cartRepo.save(cart);
		return mapToCartResponseDTO(cart);
	}

	@Override
	public CartItemResponseDTO getCartItem(Long userId, Long cartItemId) {
		Cart cart=getCart(userId);
		CartItem item=findCartItemById(cartItemId);
		if(!item.getCart().getId().equals(cart.getId()))
		{
			throw new ResourceNotFoundException("CartItem","id", item);
		}
		return mapToCartItemResponseDTO(item);
	}

	@Override
	public boolean isProductInCart(Long userId, Long productId) {
		Cart cart=getCart(userId);
		return cartItemRepo.existsByCartIdAndProductId(cart.getId(), productId);
	}

	@Override
	@PreAuthorize("hasRole('USER')")
	public CartResponseDTO incrementItemQuantity(Long userId, Long productId, int qty) {
		if(qty<0)
		{
			throw new IllegalArgumentException("Quantity must be positive");
		}
		Cart cart=getCart(userId);
	    Optional<CartItem> optional=cartItemRepo.findByCartIdAndProductId(cart.getId(), productId);
	    if(!optional.isPresent())
	    {
	    	throw new ResourceNotFoundException("CartItem","productId", productId); 
	    }
	    CartItem cartItem=optional.get();
	    int newQty=cartItem.getQuantity()+qty;
		validateProductAvailability(cartItem.getProduct(),newQty);
		cartItem.setQuantity(newQty);
		cartItem.calculateSubTotal();
		cart.recalculateTotals();
		cartRepo.save(cart);
		return mapToCartResponseDTO(cart);
	}

	@Override
	@PreAuthorize("hasRole('USER')")
	public CartResponseDTO decrementItemQuantity(Long userId, Long productId, int qty) {
		if(qty<0)
		{
			throw new IllegalArgumentException("Quantity must be positive");
		}
		Cart cart=getCart(userId);
	    Optional<CartItem> optional=cartItemRepo.findByCartIdAndProductId(cart.getId(), productId);
	    if(!optional.isPresent())
	    {
	    	throw new ResourceNotFoundException("CartItem","productId", productId); 
	    }
	    CartItem cartItem=optional.get();
	    int newQty=cartItem.getQuantity()-qty;
	    
		if(newQty<=0)
		{
			cart.removeItem(cartItem);
		}else {
			cartItem.setQuantity(newQty);
			cartItem.calculateSubTotal();
		}
		cart.recalculateTotals();
		cartRepo.save(cart);
		return mapToCartResponseDTO(cart);
	}
	

}
