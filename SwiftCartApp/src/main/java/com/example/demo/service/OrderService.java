package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.request.PlaceOrderRequestDTO;
import com.example.demo.dto.request.UpdateOrderStatusRequestDto;
import com.example.demo.dto.response.OrderResponseDto;
import com.example.demo.dto.response.PageResponseDTO;

public interface OrderService {
    String placeOrder(PlaceOrderRequestDTO dto);
    OrderResponseDto getOrderById(Long id);
    OrderResponseDto getOrderByOrderNumber(String orderNumber);
    List<OrderResponseDto> getOrdersByUserId(Long userId);
    PageResponseDTO<OrderResponseDto> getAllOrdersPaginated(int page,int size,String sortDir);
    List<OrderResponseDto> getOrdersByStatus(String status);
    OrderResponseDto updateOrderStatus(Long orderId,UpdateOrderStatusRequestDto dto);
    OrderResponseDto cancelOrder(Long orderId,String reason);
	PageResponseDTO<OrderResponseDto> searchOrders(String keyword, int page, int size);
}
