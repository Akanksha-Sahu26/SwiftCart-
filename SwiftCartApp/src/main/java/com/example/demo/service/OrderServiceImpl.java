package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.example.demo.dto.request.PlaceOrderRequestDTO;
import com.example.demo.dto.request.UpdateOrderStatusRequestDto;
import com.example.demo.dto.response.OrderItemResponseDto;
import com.example.demo.dto.response.OrderResponseDto;
import com.example.demo.dto.response.PageResponseDTO;
import com.example.demo.entity.Cart;
import com.example.demo.entity.CartItem;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.exception.EmptyCartException;
import com.example.demo.exception.InsufficientStockException;
import com.example.demo.exception.InvalidOperationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.OrderItemRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService{
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final AIService aiService;
	@Override
	@Transactional
	@PreAuthorize("hasRole('USER')")
	public String placeOrder(PlaceOrderRequestDTO dto) {
		// Fetch user
		User user=userRepository.findById(dto.getUserId()).orElseThrow(()->new ResourceNotFoundException("User","id", dto.getUserId()));
		// fetch cart with items
		Cart cart=cartRepository.findByUserIdWithItems(user.getId()).orElseThrow(()->new ResourceNotFoundException("Cart","userId", dto.getUserId()));
		// validate cart is not empty
		if(cart.getCartItems().isEmpty())
		{
			throw new EmptyCartException("Cannot place order with an empty cart");
		}
		// create safe copy (avoid concurrent modification)
		List<CartItem> cartItems=new ArrayList<>(cart.getCartItems());
		for(CartItem cartItem:cartItems)
		{
			Product product=cartItem.getProduct();
			if(!product.getIsAvailable())
			{
				throw new InsufficientStockException(product.getName() + " is not available");
			}
			if(product.getStockQuantity()<cartItem.getQuantity())
			{
				throw new InsufficientStockException(
	                    "Insufficient stock for " + product.getName() +
	                    ". Available: " + product.getStockQuantity() +
	                    ", Requested: " + cartItem.getQuantity()
	            );
			}
		}
		// calculate total amount
		double totalAmount = 0.0;

		for (CartItem item : cartItems) {
		    totalAmount+=item.getSubTotal();
		}
		// create order
		Order order=Order.builder()
				.user(user)
				.totalAmount(totalAmount)
				.notes(dto.getNotes())
				.status(Order.STATUS_CONFIRMED)
				.build();
		Order savedOrder=orderRepository.save(order);
		// create orderItems + reduce stock
		List<OrderItem> orderItems=new ArrayList<>();
		for(CartItem item:cartItems)
		{
			OrderItem orderItem=OrderItem.formCartItem(item);
			orderItem.setOrder(savedOrder);
			orderItems.add(orderItem);
			// decrease stock
			productRepository.decreaseStock(item.getProduct().getId(), item.getQuantity());
		}
		orderItemRepository.saveAll(orderItems);
		savedOrder.setOrderItems(orderItems);
		// clear cart
		cart.getCartItems().clear();
		cart.setTotalItem(0);
		cart.setTotalAmount(0.0);
		cartRepository.save(cart);
		return aiService.generateOrderSummary(mapToOrderResponseDto(savedOrder));
	}

	@Override
	public OrderResponseDto getOrderById(Long id) {
		Optional<Order> opt=orderRepository.findById(id);
		if(!opt.isPresent())
		{
			throw new ResourceNotFoundException("Order", "OrderId", id);
		}
		return mapToOrderResponseDto(opt.get());
	}

	@Override
	public OrderResponseDto getOrderByOrderNumber(String orderNumber) {
		Optional<Order> opt=orderRepository.findByOrderNumberWithItems(orderNumber);
		if(!opt.isPresent())
		{
			throw new ResourceNotFoundException("Order", "OrderNumber", orderNumber);
		}
		return mapToOrderResponseDto(opt.get());
	}

	@Override
	public List<OrderResponseDto> getOrdersByUserId(Long userId) {
		List<Order> orders=orderRepository.findByUserIdOrderByOrderDateDesc(userId);
		List<OrderResponseDto> resp=new ArrayList<>();
		for(Order order:orders)
		{
			resp.add(mapToOrderResponseDto(order));
		}
		return resp;
	}

	@Override
	public PageResponseDTO<OrderResponseDto> getAllOrdersPaginated(int page, int size, String sortDir) {
		 // 1. Determine sorting direction
	    Sort sort = sortDir.equalsIgnoreCase("asc") 
	            ? Sort.by("id").ascending()
	            : Sort.by("id").descending();

	    // 2. Create Pageable object
	    Pageable pageable = PageRequest.of(page, size, sort);

	    // 3. Fetch data from DB
	    Page<Order> orderPage = orderRepository.findAll(pageable);
	    return mapToPageResponseDTO(orderPage);
	}

	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public List<OrderResponseDto> getOrdersByStatus(String status) {
		List<Order> orders=orderRepository.findByStatus(status);
		List<OrderResponseDto> resp=new ArrayList<>();
		for(Order order:orders)
		{
			resp.add(mapToOrderResponseDto(order));
		}
		return resp;
	}

	@Override
	public OrderResponseDto updateOrderStatus(Long orderId, UpdateOrderStatusRequestDto dto) {
		Optional<Order> opt=orderRepository.findById(orderId);
		if(!opt.isPresent())
		{
			throw new ResourceNotFoundException("Order", "OrderId", orderId);
		}	
		Order order=opt.get();
		validateStatusTransition(order.getStatus(), dto.getStatus());
		order.setStatus(dto.getStatus());
		if(order.STATUS_CANCELLED.equals(dto.getStatus()))
		{
			restoreStock(order);
		}
		 if (dto.getNotes() != null 
		            && !dto.getNotes().isEmpty()) {

		        String existingNotes = order.getNotes() != null 
		                ? order.getNotes() + "\n" 
		                : "";

		        order.setNotes(existingNotes 
		                + "[" + LocalDateTime.now() + "] " 
		                + dto.getNotes());
		    }
		 Order updatedOrder=orderRepository.save(order);
		 return mapToOrderResponseDto(updatedOrder);
	}

	@Override
	public OrderResponseDto cancelOrder(Long orderId, String reason) {
		Optional<Order> opt=orderRepository.findById(orderId);
		if(!opt.isPresent())
		{
			throw new ResourceNotFoundException("Order", "OrderId", orderId);
		}	
		Order order=opt.get();
		if(!Order.STATUS_CONFIRMED.equals(order.getStatus()))
		{
			throw new InvalidOperationException("Cannot cancel the order");
		}
		order.setStatus(Order.STATUS_CANCELLED);
		String existingNotes = order.getNotes() != null 
                ? order.getNotes() + "\n" 
                : "";

        order.setNotes(existingNotes 
                + "[" + LocalDateTime.now() + "] " 
                + reason);
        restoreStock(order);
        Order cancelledOrder=orderRepository.save(order);
		 return mapToOrderResponseDto(cancelledOrder);
	}
	private void validateStatusTransition(String currentStatus,String newStatus)
	{
		if(Order.STATUS_CONFIRMED.equals(currentStatus))
		{
			if(!Order.STATUS_CANCELLED.equals(newStatus))
			{
				throw new InvalidOperationException("This transition cannot be done");
			}
		}else if(Order.STATUS_CANCELLED.equals(currentStatus))
		{
			throw new InvalidOperationException("This transition cannot be done");
		}
	}
	// Restore stock when order is cancelled
	private void restoreStock(Order order) {

	    if (order == null || order.getOrderItems() == null) {
	        return;
	    }

	    for (OrderItem orderItem : order.getOrderItems()) {

	        Product product = orderItem.getProduct();

	        if (product != null) {
	            int restoredQuantity = orderItem.getQuantity();

	            // Restore stock
	            product.setStockQuantity(product.getStockQuantity() + restoredQuantity);
	        }
	    }
	}
	private OrderResponseDto mapToOrderResponseDto(Order order)
	{
		int	totalItems=0;
		for(OrderItem orderItem:order.getOrderItems())
		{
			totalItems+=orderItem.getQuantity();
		}
		List<OrderItemResponseDto> items=new ArrayList<>();
		List<OrderItem> orderItems=order.getOrderItems();
		for(OrderItem orderItem:orderItems)
		{
			items.add(mapToOrderItemResponseDto(orderItem));
		}
		
		return OrderResponseDto.builder()
				.id(order.getId())
				.orderNumber(order.getOrderNumber())
				.userId(order.getUser().getId())
				.username(order.getUser().getFullName())
				.userEmail(order.getUser().getEmail())
				.orderItems(items)
				.totalItems(totalItems)
				.totalAmount(order.getTotalAmount())
				.status(order.getStatus())
				.notes(order.getNotes())
				.orderDate(order.getOrderDate())
				.build();
	}
	private OrderItemResponseDto mapToOrderItemResponseDto(OrderItem orderItem)
	{
		return OrderItemResponseDto.builder()
				.id(orderItem.getId())
				.productId(orderItem.getProduct().getId())
				.productImage(orderItem.getProduct().getImageUrl())
				.productName(orderItem.getProductName())
				.productSku(orderItem.getProductSku())
				.build();
	}
	private PageResponseDTO<OrderResponseDto> mapToPageResponseDTO(Page<Order> orderPage)
	{
		List<OrderResponseDto> orders=new ArrayList<>();
		for(Order order:orderPage.getContent())
		{
			orders.add(mapToOrderResponseDto(order));
		}
		return PageResponseDTO.<OrderResponseDto>builder()
				.content(orders)
				.pageNumber(orderPage.getNumber())
				.pageSize(orderPage.getSize())
				.totalElements(orderPage.getTotalElements())
				.totalPages(orderPage.getTotalPages())
				.first(orderPage.isFirst())
				.last(orderPage.isLast())
				.hasNext(orderPage.hasNext())
				.hasPrevious(orderPage.hasPrevious())
				.build();
	}

	@Override
	public PageResponseDTO<OrderResponseDto> searchOrders(String keyword, int page, int size) {
	    Pageable pageable = PageRequest.of(page, size);
	    Page<Order> orderPage = orderRepository.searchOrders(keyword, pageable);
	    return mapToPageResponseDTO(orderPage);
	}

}
