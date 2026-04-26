package com.example.demo.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="carts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cart {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
	
	@OneToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="user_id",nullable=false,unique=true)
	private User user;
	@OneToMany(mappedBy="cart",cascade=CascadeType.ALL,orphanRemoval=true)
	@Builder.Default
	private List<CartItem> cartItems=new ArrayList<>();
	@Builder.Default
	private double totalAmount=0.0;
	@Column(nullable=false)
	@Builder.Default
	private Integer totalItem=0;
	@CreationTimestamp
	@Column(updatable=false)
	private LocalDateTime createdAt;
	@UpdateTimestamp
	private LocalDateTime updatedAt;
    
	// Helper methods
	public void addCartItem(CartItem item)
	{
		cartItems.add(item);
		item.setCart(this);
		recalculateTotals();
	}
	public void removeItem(CartItem item)
	{
		cartItems.remove(item);
		item.setCart(null);
		recalculateTotals();
		
	}
	public void recalculateTotals()
	{
		int totalItemCount=0;
		double total=0.0;
		for(CartItem item:cartItems)
		{
			totalItemCount+=item.getQuantity();
			total+=item.getSubTotal();
		}
		this.totalItem=totalItemCount;
		this.totalAmount=total;
	}
	public void clearCart()
	{
		for(CartItem item:new ArrayList<>(cartItems))
		{
		  item.setCart(null); // This is item will automatically be removed from the table due to orpahnRemoval=true
		}
		cartItems.clear();
		this.totalItem=0;
		this.totalAmount=0.0;
	}
}
