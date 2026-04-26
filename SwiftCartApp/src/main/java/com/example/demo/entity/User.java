package com.example.demo.entity;

import java.util.List;
import java.util.ArrayList;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
   private Long id;
	@Column(nullable=false,length=100)
   private String fullName;
	@Column(nullable=false,unique=true,length=100)
   private String email;
	@Column(nullable=false)
   private String password;
	@Column(length=15)
   private String phone;
	@Column(length=255)
   private String address;
	@Column(nullable=false)
   @Builder.Default
   private boolean isActive=true;
	@OneToOne(mappedBy="user",cascade=CascadeType.ALL,orphanRemoval=true)
   private Cart cart;
   @Builder.Default // we want orders to point to a list by default and not to null
   @OneToMany(mappedBy="user",cascade=CascadeType.ALL,orphanRemoval=true)
   private List<Order> orders=new ArrayList<>();
   @Builder.Default
   private String role="ROLE_USER";
}
