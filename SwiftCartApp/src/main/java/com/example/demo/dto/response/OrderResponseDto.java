package com.example.demo.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.entity.OrderItem;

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
public class OrderResponseDto {
	private Long id;
	private String orderNumber;
	private Long userId;
	private String username;
	private String userEmail;
	private List<OrderItemResponseDto> orderItems;
	private Double totalAmount;
	private Integer totalItems;
	private String status;
	private String notes;
	private LocalDateTime orderDate;
}
