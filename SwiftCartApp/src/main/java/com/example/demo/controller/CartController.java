package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.request.AddToCartRequestDTO;
import com.example.demo.dto.request.UpdateCartItemRequestDTO;
import com.example.demo.dto.response.ApiResponseDTO;
import com.example.demo.dto.response.CartItemResponseDTO;
import com.example.demo.dto.response.CartResponseDTO;
import com.example.demo.service.CartServiceImpl;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins="*")
public class CartController {
     private CartServiceImpl service;
   @Autowired
	public CartController(CartServiceImpl service) {
		super();
		this.service = service;
	}
   @GetMapping("/{userId}")
   public ResponseEntity<ApiResponseDTO<CartResponseDTO>> getCart(@PathVariable Long userId) {
	   CartResponseDTO cartResponseDTO=service.getCartByUserId(userId);
	   return ResponseEntity.ok(ApiResponseDTO.success(cartResponseDTO));
	}
   @PostMapping("/{userId}/items")
   public ResponseEntity<ApiResponseDTO<CartResponseDTO>> addItemToCart(@PathVariable Long userId,@Valid @RequestBody AddToCartRequestDTO dto) {
	   CartResponseDTO cartResponseDTO=service.addItemToCart(userId, dto);
	   return ResponseEntity.ok(ApiResponseDTO.success("Item added successfully!",cartResponseDTO));
	}
   @PutMapping("/{userId}/items/{cartItemId}")
   public ResponseEntity<ApiResponseDTO<CartResponseDTO>> updateCartItem(@PathVariable Long userId,@Valid @RequestBody UpdateCartItemRequestDTO dto,@PathVariable Long carrtItemId) {
	   CartResponseDTO cartResponseDTO=service.updateCartItem(userId, carrtItemId, dto);
	   return ResponseEntity.ok(ApiResponseDTO.success("Item updated successfully!",cartResponseDTO));
	}
   @DeleteMapping("/{userId}/items/{cartItemId}")
   public ResponseEntity<ApiResponseDTO<CartResponseDTO>> removeItemFromCart(@PathVariable Long userId,@PathVariable Long cartItemId) {
	   CartResponseDTO cartResponseDTO=service.removeItemFromCart(userId, cartItemId);
	   return ResponseEntity.ok(ApiResponseDTO.success("Item removed successfully!",cartResponseDTO));
	}
   @DeleteMapping("/{userId}/clear")
   public ResponseEntity<ApiResponseDTO<CartResponseDTO>> emptyCart(@PathVariable Long userId) {
	   CartResponseDTO cartResponseDTO=service.clearCart(userId);
	   return ResponseEntity.ok(ApiResponseDTO.success("Cart cleared successfully!",cartResponseDTO));
	}
   @GetMapping("/{userId}/items/{cartItemId}")
   public ResponseEntity<ApiResponseDTO<CartItemResponseDTO>> getCartItem(@PathVariable Long userId,@PathVariable Long cartItemId) {
	   CartItemResponseDTO dTO=service.getCartItem(userId, cartItemId);
	   return ResponseEntity.ok(ApiResponseDTO.success(dTO));
	}
   
   @GetMapping("/{userId}/check-product/{productId}")
   public ResponseEntity<ApiResponseDTO<Void>> isProductInCart(@PathVariable Long userId,@PathVariable Long productId) {
	    boolean inCart=service.isProductInCart(userId, productId);
	   return ResponseEntity.ok(ApiResponseDTO.success(inCart?"Product is present in the cart":"Product is not present in the cart"));
	}
   
   @PatchMapping("/{userId}/products/{productId}/increment")
   public ResponseEntity<ApiResponseDTO<CartResponseDTO>> incrementQuantity(@PathVariable Long userId,@PathVariable Long productId,@RequestParam(defaultValue = "1") int qty ) {
	   CartResponseDTO cartResponseDTO=service.incrementItemQuantity(userId, productId, qty);
	   return ResponseEntity.ok(ApiResponseDTO.success("Item quantity incremented  successfully!",cartResponseDTO));
	}
   @PatchMapping("/{userId}/products/{productId}/decrement")
   public ResponseEntity<ApiResponseDTO<CartResponseDTO>> decrementQuantity(@PathVariable Long userId,@PathVariable Long productId,@RequestParam(defaultValue = "1") int qty ) {
	   CartResponseDTO cartResponseDTO=service.decrementItemQuantity(userId, productId, qty);
	   return ResponseEntity.ok(ApiResponseDTO.success("Item quantity decrement  successfully!",cartResponseDTO));
	}
}

