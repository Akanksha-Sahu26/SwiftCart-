package com.example.demo.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequestDTO {
	
    @Size(min=2,max=100,message="Full name must be between 2 and 100 chars")
	private String fullName;
	@Email(message = "Please provide valid email address")
    @Size(max=150,message="Email cannot be beyond 150 chars")
	private String email;
    @Size(min=6,max=100,message="Password must be between 6-100 chars")
	private String password;
	@Pattern(regexp = "^[0-9]{10}$",message = "Phone number must be of exactly 10 digits only")
	private String phone;
    @Size(max=255,message="Address must not exceed 255 chars")
	private String address;
}
