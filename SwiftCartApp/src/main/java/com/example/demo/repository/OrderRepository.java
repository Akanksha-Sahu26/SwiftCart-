package com.example.demo.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long>{
	
   List<Order> findByUserIdOrderByOrderDateDesc(Long userId);
    // returns orders of a specific user based on pagination
   Page<Order> findByUserId(Long userId,Pageable pageable);
   
   // List of orders based on status
   List<Order> findByStatus(String status);
   
   @Query("Select o from Order o "+
	        "LEFT JOIN FETCH o.orderItems oi "+
			"LEFT JOIN FETCH oi.product "+
	        "where o.id=:orderId"
			)
   Optional<Order> findByIdWithItems(@Param("orderId") Long orderId);
   

   // Find order by order number with items
   @Query("SELECT o FROM Order o " +
          "LEFT JOIN FETCH o.orderItems oi " +
          "LEFT JOIN FETCH oi.product " +
          "WHERE o.orderNumber = :orderNumber")
   Optional<Order> findByOrderNumberWithItems(@Param("orderNumber") String orderNumber);

   // Search orders
   @Query("SELECT o FROM Order o WHERE " +
          "o.orderNumber LIKE %:keyword% " +
          "OR o.user.fullName LIKE %:keyword% " +
          "OR o.user.email LIKE %:keyword%")
   Page<Order> searchOrders(@Param("keyword") String keyword, Pageable pageable);
}
