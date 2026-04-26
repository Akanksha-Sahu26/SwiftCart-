package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.request.PlaceOrderRequestDTO;
import com.example.demo.dto.request.UpdateOrderStatusRequestDto;
import com.example.demo.dto.response.ApiResponseDTO;
import com.example.demo.dto.response.OrderResponseDto;
import com.example.demo.dto.response.PageResponseDTO;
import com.example.demo.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins="*")
public class OrderController {
	
  private final OrderService service;
@Autowired
public OrderController(OrderService service) {
	super();
	this.service = service;
}
@PostMapping
public ResponseEntity<ApiResponseDTO<String>> placeOrder(@Valid @RequestBody PlaceOrderRequestDTO req)
{
	String resp=service.placeOrder(req);
	return new ResponseEntity<>(
			ApiResponseDTO.success("Order placed succesfully", resp),
			HttpStatus.CREATED
			);
}
@GetMapping("/{orderId}")
public ResponseEntity<ApiResponseDTO<OrderResponseDto>> getOrderById(@PathVariable Long orderId)
{
	OrderResponseDto order=service.getOrderById(orderId);
	return ResponseEntity.ok(ApiResponseDTO.success(order));
}
  
@GetMapping("/number/{orderNumber}")
public ResponseEntity<ApiResponseDTO<OrderResponseDto>> getOrderByOrderNumber(@PathVariable String orderNumber)
{
	OrderResponseDto order=service.getOrderByOrderNumber(orderNumber);
	return ResponseEntity.ok(ApiResponseDTO.success(order));
}

@GetMapping("/user/{userId}")
public ResponseEntity<ApiResponseDTO<List<OrderResponseDto>>> getOrdersByUserId(@PathVariable Long userId)
{
	List<OrderResponseDto> resp=service.getOrdersByUserId(userId);
	return ResponseEntity.ok(ApiResponseDTO.success("Fetched "+resp.size()+" orders",resp));
}
@GetMapping("/status/{status}")
public ResponseEntity<ApiResponseDTO<List<OrderResponseDto>>> getOrdersByStatus(@PathVariable String status)
{
	List<OrderResponseDto> order=service.getOrdersByStatus(status);
	return ResponseEntity.ok(ApiResponseDTO.success(order));
}
@PatchMapping("/{orderId}/status")
public ResponseEntity<ApiResponseDTO<OrderResponseDto>> updateOrderStatus(@PathVariable Long orderId,@Valid @RequestBody UpdateOrderStatusRequestDto dto)
{
	OrderResponseDto order=service.updateOrderStatus(orderId, dto);
	return ResponseEntity.ok(ApiResponseDTO.success("Order status updated successfully",order));
}
@PostMapping("/{orderId}/cancel")
public ResponseEntity<ApiResponseDTO<OrderResponseDto>> cancelOrder(@PathVariable Long orderId,@RequestParam(required = false,defaultValue = "Customer requested cancellation") String reason)
{
	OrderResponseDto order=service.cancelOrder(orderId, reason);
	return ResponseEntity.ok(ApiResponseDTO.success("Order cancelled successfully",order));
}
@GetMapping("/search-orders")
public ResponseEntity<ApiResponseDTO<PageResponseDTO<OrderResponseDto>>> searchOrders(
		@RequestParam String keyword,
		@RequestParam(defaultValue = "0")int page,
		@RequestParam(defaultValue = "10")int size)
{
    PageResponseDTO<OrderResponseDto> orders=service.searchOrders(keyword, page, size);	;
	return ResponseEntity.ok(ApiResponseDTO.success(orders));
}

@GetMapping
public ResponseEntity<ApiResponseDTO<PageResponseDTO<OrderResponseDto>>> getAllOrdersPaginated(
		@RequestParam(defaultValue = "0")int page,
		@RequestParam(defaultValue = "10")int size,
		@RequestParam(defaultValue = "orderDate")String sortBy,
		@RequestParam(defaultValue = "desc")String sortDir)
{
    PageResponseDTO<OrderResponseDto> orders=service.getAllOrdersPaginated(page, size, sortDir)	;
	return ResponseEntity.ok(ApiResponseDTO.success(orders));
}

}
