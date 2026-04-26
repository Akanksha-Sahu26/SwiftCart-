package com.example.demo.service;

import com.example.demo.dto.request.AddToCartRequestDTO;
import com.example.demo.dto.request.UpdateCartItemRequestDTO;
import com.example.demo.dto.response.CartItemResponseDTO;
import com.example.demo.dto.response.CartResponseDTO;

public interface CartService {
   
	CartResponseDTO getCartByUserId(Long userId);
	CartResponseDTO addItemToCart(Long userId,AddToCartRequestDTO dto);
	CartResponseDTO updateCartItem(Long userId,Long cartItemId,UpdateCartItemRequestDTO dto);
	CartResponseDTO removeItemFromCart(Long userId,Long cartItemId);
	CartResponseDTO clearCart(Long userId);
	CartItemResponseDTO getCartItem(Long userId,Long cartItemId);
	boolean isProductInCart(Long userId,Long productId);
	CartResponseDTO incrementItemQuantity(Long userId,Long productId,int qty);
	CartResponseDTO decrementItemQuantity(Long userId,Long productId,int qty);
}
