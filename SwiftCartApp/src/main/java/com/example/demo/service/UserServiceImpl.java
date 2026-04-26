package com.example.demo.service;



import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.request.UpdateUserRequestDTO;
import com.example.demo.dto.request.UserRequestDTO;
import com.example.demo.dto.response.UserResponseDTO;
import com.example.demo.entity.Cart;
import com.example.demo.entity.User;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.UserRepository;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class UserServiceImpl implements UserService{
	@Autowired
	private UserRepository userRepo;
	@Autowired
	private PasswordEncoder passwordEncoder;
    private User findUserById(Long id)
    {
    	Optional<User> opt=userRepo.findById(id);
    	if(opt.isPresent())
    	{
    		return opt.get();
    	}
    	throw new ResourceNotFoundException("User", "id", id);
    }
    private UserResponseDTO mapToResponse(User user)
    {
    	return UserResponseDTO.builder()
    			.id(user.getId())
    			.fullName(user.getFullName())
    			.email(user.getEmail())
    			.phone(user.getPhone())
    			.address(user.getAddress())
    			.isActive(user.isActive())
    			.build();
    }
    public UserResponseDTO createUser(UserRequestDTO userRequestDTO)
    {
    	if(existsByEmail(userRequestDTO.getEmail()))
    	{
    		throw new DuplicateResourceException("User", "Email", userRequestDTO.getEmail());
    	}
    	User user=User.builder()
    			.fullName(userRequestDTO.getFullName())
    			.email(userRequestDTO.getEmail())
    			.password(passwordEncoder.encode(userRequestDTO.getPassword()))
    			.phone(userRequestDTO.getPhone())
    			.address(userRequestDTO.getAddress())
    			.role("ROLE_USER")
                .build();
    	// create cart for user
    	Cart cart=Cart.builder()
    			.user(user)
    			.build();
    	user.setCart(cart);
    	User savedUser=  userRepo.save(user);
    	return mapToResponse(savedUser);
    }
	@Override
	public UserResponseDTO getUserById(Long id) {
		User user=findUserById(id);
		return mapToResponse(user);
	}
	@Override
	public UserResponseDTO getUserByEmail(String email) {
		Optional<User> user=userRepo.findByEmail(email);
		if(user.isPresent())
		{
			return mapToResponse(user.get());
		}else {
			throw new ResourceNotFoundException("User","Email", email);
		}
	}
	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public List<UserResponseDTO> getAllUsers() {
		List<User> users=userRepo.findAll();
		List<UserResponseDTO> responseDTO=new ArrayList<>();
		for(User user:users)
		{
			responseDTO.add(mapToResponse(user));
		}
		return responseDTO;
	}
	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public List<UserResponseDTO> getActiveUsers() {
		List<User> users=userRepo.findByIsActiveTrue();
		List<UserResponseDTO> responseDTO=new ArrayList<>();
		for(User user:users)
		{
			responseDTO.add(mapToResponse(user));
		}
		return responseDTO;
	}
	@Override
	public UserResponseDTO updateUser(Long id, UpdateUserRequestDTO upd) {
		User user=findUserById(id);
		if(upd.getFullName()==null && upd.getPassword()==null && upd.getPhone()==null && upd.getEmail()==null && upd.getAddress()==null)
		{
			throw new IllegalArgumentException("Atleast one field is required for updation");
		}
		if(upd.getFullName()!=null)
		{
			if(upd.getFullName().isBlank())
			{
				throw new IllegalArgumentException("Full name cannot be blank");
			}
			user.setFullName(upd.getFullName());
		}
		if(upd.getPassword()!=null)
		{
			if(upd.getPassword().isBlank())
			{
				throw new IllegalArgumentException("Password cannot be blank");
			}
			user.setPassword(upd.getPassword());
		}
		
		if(upd.getPhone()!=null)
		{
			if(upd.getPhone().isBlank())
			{
				throw new IllegalArgumentException("Phone no cannot be blank");
			}
			user.setPhone(upd.getPhone());
		}
		if(upd.getEmail()!=null)
		{
			if(upd.getEmail().isBlank())
			{
				throw new IllegalArgumentException("Email cannot be blank");
			}
			String newEmail=upd.getEmail().trim();
			if(!newEmail.equals(user.getEmail()) && userRepo.existsByEmail(newEmail))
			{
				throw new DuplicateResourceException("User","email",newEmail);
			}
			user.setEmail(newEmail);
		}
		if(upd.getAddress()!=null)
		{
			if(upd.getAddress().isBlank())
			{
				throw new IllegalArgumentException("Address cannot be blank");
			}
			user.setAddress(upd.getAddress().trim());
		}
		User updateUser=userRepo.save(user);
		return mapToResponse(updateUser);
		
	}
	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public void activateUser(Long id) {
		User user=findUserById(id);
		user.setActive(true);
		userRepo.save(user);
		
	}
	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public void deActivateUser(Long id) {
		User user=findUserById(id);
		user.setActive(false);
		userRepo.save(user);
	}
	@Override
	@PreAuthorize("hasRole('ADMIN')")
	public List<UserResponseDTO> searchUser(String keyword) {
		List<User> users=userRepo.searchByNameOrEmail(keyword);
		List<UserResponseDTO> responseDTO=new ArrayList<>();
		for(User user:users)
		{
			responseDTO.add(mapToResponse(user));
		}
		return responseDTO;
	}
	@Override
	public boolean existsByEmail(String email) {
		return userRepo.existsByEmail(email);
	}
	@Override
	public UserResponseDTO createAdmin(UserRequestDTO userRequestDTO) {
		if(existsByEmail(userRequestDTO.getEmail()))
    	{
    		throw new DuplicateResourceException("User", "Email", userRequestDTO.getEmail());
    	}
    	User user=User.builder()
    			.fullName(userRequestDTO.getFullName())
    			.email(userRequestDTO.getEmail())
    			.password(passwordEncoder.encode(userRequestDTO.getPassword()))
    			.phone(userRequestDTO.getPhone())
    			.address(userRequestDTO.getAddress())
    			.role("ROLE_ADMIN")
                .build();
    	User savedUser=  userRepo.save(user);
    	return mapToResponse(savedUser);	
	}
}
